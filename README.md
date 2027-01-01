# NEMA — N Encryption Methods Algorithm

NEMA is **not a new cipher**. It is a small Java framework that composes
several simple, well-known transformations into *layers*, where the number
and order of layers are derived from a key. It is intended for learning,
experimentation, and puzzle/CTF-style use — **not** for protecting real
secrets (see [Security notes](#security-notes)).

- Layers are selected by a **function key** (one hex digit per layer).
- Each layer receives a shared **public key** derived from one or more user
  keys.
- Optional **zero-run compression** is applied before encryption and undone
  after decryption.
- Ciphertext is exchanged as a **lowercase hex string**, so it is safe to
  copy/paste, store in JSON, or put in a URL.

---

## Contents

- [How it works](#how-it-works)
- [Requirements](#requirements)
- [Build](#build)
- [Quick start](#quick-start)
- [API](#api)
- [Layers](#layers)
- [Compression](#compression)
- [Key generation](#key-generation)
- [Project layout](#project-layout)
- [Tests](#tests)
- [Security notes](#security-notes)
- [License](#license)

---

## How it works

Encryption is a pipeline of independent transformations:

```
plaintext --UTF-8--> bytes --[compress]--> bytes
        --layer(select(fk[0]))--> bytes
        --layer(select(fk[1]))--> bytes
        ...
        --layer(select(fk[n-1]))--> bytes --hex--> ciphertext
```

Decryption applies the **inverse of each layer in reverse order**, then
decompresses:

```
ciphertext --hex--> bytes
        --layer(select(fk[n-1]))^-1--> bytes
        ...
        --layer(select(fk[0]))^-1--> bytes --[decompress]--> bytes
        --UTF-8--> plaintext
```

- `fk` is the **function key**: a hex string. Each character selects one
  layer (see [Layers](#layers)). Its length is the number of layers.
- `key` (and any extra keys) are merged by XOR into a single **public key**
  that every layer reads from.
- Unknown selectors fall back to the `default` layer, so an out-of-range
  digit never crashes encryption.

Because each layer is its own `Encryptable`, you can use them standalone,
reorder them, or add your own without touching `Nema`.

---

## Requirements

- **Java**: JDK 8 or newer (the code uses `java.nio.charset.StandardCharsets`
  and lambdas).
- **Build**: Apache Ant (the repo ships `build.xml`) — or compile manually,
  see below.
- **Tests**: JUnit 4 (`junit:junit:4.x` on the classpath).
- **Source encoding**: UTF-8. The build **must** pass
  `-encoding UTF-8` to `javac`, otherwise non-ASCII test strings are mangled
  at compile time.

---

## Build

### With Ant

```bash
ant clean
ant compile      # classes -> build/classes
ant test         # runs JUnit tests in test/
ant jar          # -> dist/NEMA.jar
```

Make sure `build.xml` sets `encoding="UTF-8"` on the `javac` task, e.g.:

```xml
<javac srcdir="src" destdir="build/classes"
       encoding="UTF-8" includeantruntime="false">
  <classpath refid="compile.classpath"/>
</javac>
```

### Manually (no Ant)

```bash
mkdir -p build/classes
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -d build/classes @sources.txt
```

For tests you'll also need JUnit on the classpath:

```bash
javac -encoding UTF-8 -cp build/classes:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar \
      -d build/test-classes test/*.java
java  -cp build/classes:build/test-classes:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar \
      org.junit.runner.JUnitCore NEMATest LayerRoundTripTest
```

---

## Quick start

```java
import nema.Nema;

public class Demo {
    public static void main(String[] args) {
        // Generate keys (or supply your own fixed ones)
        String functionKey = Nema.generateFunctionsKey(); // e.g. "3a1f07c9"
        String key         = Nema.generateKey();          // 32 hex digits

        Nema nema = new Nema(functionKey, key);           // no compression
        // Compression is only useful for compressible plaintext (text, logs,
        // structured data). It does nothing for short messages or random data.
        // Nema nema = new Nema(true, functionKey, key);  // with compression
        String plaintext = "hello, NEMA";
        String cipher    = nema.encrypt(plaintext);       // lowercase hex
        String recovered = nema.decrypt(cipher);

        System.out.println("cipher   = " + cipher);
        System.out.println("recovered= " + recovered);
        // recovered.equals(plaintext) == true
    }
}
```

> **Keys must round-trip.** Keep the same `functionKey` and `key` for
> encryption and decryption — different values produce a different layer
> sequence and will not decode.

---

## API

### `nema.Nema`

| Member | Description |
|---|---|
| `Nema(String functionKey, String key, String... extraKeys)` | Build with no compression. |
| `Nema(boolean compress, String functionKey, String key, String... extraKeys)` | Same, with compression toggled. |
| `String encrypt(String plaintext)` | UTF-8-encode, layer-encrypt, return **lowercase hex**. |
| `String decrypt(String cipherHex)` | Parse hex, layer-decrypt, return UTF-8 plaintext. |
| `static String generateKey()` | 32-hex-digit (128-bit) random key. |
| `static String generateFunctionsKey()` | Random layer sequence; length is 1×–1.5× the number of registered layers. |

### `nema.Encryptable`

The unit of composition. Implement it to add a layer:

```java
public interface Encryptable {
    byte[] encrypt(byte[] message);
    byte[] decrypt(byte[] ciphertext);   // must be the exact inverse
}
```

**Contract:** for every `byte[] x`, `decrypt(encrypt(x))` must equal `x`,
including empty input, odd lengths, and bytes `0x00`/`0xFF`. Always return a
**new** array; never mutate the input. Implementations should be
**stateless** and therefore safe to share across threads.

### `nema.Providable`

```java
public interface Providable {
    Encryptable provide(byte[] key);
}
```

A factory that, given the public key, returns a configured `Encryptable`.
Register a new layer via `Nema.Encryption.addEncryptionMethod(Providable)`.

---

## Layers

Each hex digit in the function key selects one entry from
`NemaMethodsProvider`. The mapping as shipped:

| Selector | Class | Transformation |
|---|---|---|
| `default` / unknown | `XorEncryption` (constant) | XOR with a fixed 8-byte constant |
| `0` | `XorEncryption` | XOR with a fixed 16-byte constant |
| `1` | `XorEncryption` | XOR with the public key (repeating) |
| `2` | `SwitchEncryption` | Swap nibble halves within a block |
| `3` | `MatrixInverseEncryption` | Bit reverse + complement within each nibble |
| `4` | `MoveEncryption` | Substitution over the hex-digit alphabet |
| `5` | `ComplementEncryption` | XOR with `0x0F` (bitwise complement) |
| `6` | `RLRotationEncryption` | Rotate bits left/right within blocks |
| `7` | `MerrorEncryption` | Reverse bytes within blocks |
| `8` | `BitsArrangementEncryption` | Fixed 8-bit permutation per byte |

Selectors are chosen by the function key, so e.g. `"12345678"` applies
layers `1,2,3,4,5,6,7,8` in that order.

**Adding a layer:** implement `Encryptable`, then register it:

```java
Nema.Encryption.addEncryptionMethod(key -> new MyLayer(key));
// it becomes selectable by the next free hex digit
```

Run `LayerRoundTripTest` after adding one — the property test verifies the
inverse automatically.

---

## Compression

When `compress = true`, `NemaEncryption` compresses the **plaintext bytes**
before applying layers, and decompresses after removing them.

The codec (`nema.encryption_methods.Compressable`) uses **zlib** via
`java.util.zip.Deflater` / `Inflater` at the default level.

- The stream is **self-delimiting** — no length header is stored, so the
  compressed form is exactly `Deflater`'s output.
- **Fixed overhead is ~6 bytes** (2-byte zlib header + 4-byte Adler-32
  checksum). Inputs shorter than ~20 bytes will expand slightly; inputs of
  a few hundred bytes with any redundancy compress well.
- **Encrypted data does not compress.** Compression runs on the plaintext
  *before* the layers, which is the only order that helps. Compressing the
  ciphertext would gain nothing (ciphertext is incompressible) and is not
  done.
- `decompress` throws `IllegalArgumentException` on a truncated or corrupt
  stream; it never silently returns partial output.

---

## Key generation

- `generateKey()` → 32 lowercase hex digits (**16 bytes / 128 bits**), from
  `SecureRandom`.
- `generateFunctionsKey()` → a sequence of hex digits; length is randomly
  chosen between `F` and `F + F/2`, where `F` is the number of registered
  layers.
- Extra keys passed to the `Nema` constructor are XOR-merged with the first
  key into the single public key each layer sees. XOR merging is
  commutative (order does not matter) and trivially malleable — fine for a
  demo, not for production key management.

**Store the keys** if you want to decrypt later; they are not derived from
anything else.

---

## Project layout

```
.
├── build.xml                     Ant build (UTF-8!)
├── manifest.mf
├── LICENSE                       MIT
├── src/
│   └── nema/
│       ├── Nema.java             public API + Functions + key generation
│       ├── NemaEncryption.java   layer pipeline
│       ├── NemaMethodsProvider.java   selector -> layer registry
│       ├── Encryptable.java      layer interface
│       ├── Providable.java       layer factory
│       ├── HexFormatError.java
│       └── encryption_methods/
│           ├── BitsArrangementEncryption.java
│           ├── Compressable.java
│           ├── ConcatenationEncryption.java
│           ├── ComplementEncryption.java
│           ├── MatrixInverseEncryption.java
│           ├── MerrorEncryption.java
│           ├── MoveEncryption.java
│           ├── RLRotationEncryption.java
│           ├── SwitchEncryption.java
│           └── XorEncryption.java
└── test/
    ├── NEMATest.java             end-to-end (fixed + generated keys)
    └── LayerRoundTripTest.java   per-layer property tests
```

---

## Tests

Two suites:

- **`NEMATest`** — end-to-end round trips through `Nema`:
  fixed keys, generated keys, empty string, every length 1–64, non-ASCII (Arabic + emoji), and the compressed path.
- **`LayerRoundTripTest`** — per-layer property tests plus a standalone
`compressionRoundTrip` test over lengths 0–64.
  Note that `zlib` has ~6 bytes of fixed overhead, so short inputs may expand; the test asserts round-trip correctness, not a size reduction. Size reductions are demonstrated separately on large, repetitive input.


Run with `ant test`, or:

```bash
java -cp build/classes:build/test-classes:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar \
     org.junit.runner.JUnitCore NEMATest LayerRoundTripTest
```

### Adding a layer? Add these two things

1. A `check(new YourLayer(...))` case in `LayerRoundTripTest`.
2. Nothing else — the selector registration makes it reachable from `Nema`.

---

## Security notes

**Read this before using NEMA for anything that matters.**

- NEMA is **not** a cipher and has **not** been reviewed by cryptographers.
  The individual layers (XOR, bit permutation, rotation, byte reversal,
  substitution) are classical, individually weak, and **compose poorly**:
  a sequence of invertible byte-local operations is still byte-local and
  is generally vulnerable to known-plaintext analysis.
- Compression happens before encryption (correct order).
  zlib reduces plaintext length but does not hide length: the compressed ciphertext length still reveals information about the plaintext (e.g. how repetitive it was).
  If length hiding matters, pad to a fixed size before encrypting.
- Keys come from `SecureRandom` ✓, but are exchanged as plain hex strings.
  There is **no authentication**: a modified ciphertext decrypts to
  garbage without any integrity error. Do not treat "it decoded" as proof
  of authenticity.
- `generateFunctionsKey()` uses randomness for the layer *sequence*, not
  for secrecy; the sequence is part of the key.
- For real work use a vetted AEAD construction —
  **AES-GCM** or **ChaCha20-Poly1305** via the JDK's `javax.crypto` — and a
  real KDF (PBKDF2/scrypt/Argon2) if you are starting from passwords.

NEMA's value is pedagogical: it shows how layers compose, why each layer
must have an exact inverse, and why round-trip tests are non-negotiable.

---

## License

MIT — see [`LICENSE`](LICENSE).

```
MIT License

Copyright (c) <year> <copyright holders>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## Contributing

1. Fork, branch, make your change.
2. Add or update a round-trip test (`LayerRoundTripTest` for a new layer,
   `NEMATest` for API changes).
3. Keep implementations **stateless** and return **new** arrays.
4. `ant test` must pass, and the build must keep `-encoding UTF-8`.
5. Open a PR describing the layer and its inverse.
6. If you change Compressable, keep the round-trip test in LayerRoundTripTest passing and remember zlib's ~6-byte overhead when choosing test sizes.

## Acknowledgements

Layer ideas are drawn from classical pencil-and-paper transformations
(XOR, bit permutation, rotation, reversal, substitution). NEMA is a
teaching project; the interesting part is the composition, not any single
step.


# Comming
# Import in your project

### check `How to` section [here](https://jitpack.io/#emam1999/NEMA)