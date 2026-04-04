# Iris

Iris is an experimental distributed file storage system inspired by IPFS, with a strong focus on **client-side encryption** and **access-controlled data sharing**.

Unlike traditional systems, Iris ensures that:

* Files are **encrypted before leaving the client**
* Only the uploader and explicitly authorized users can decrypt them
* Nodes **store data but cannot read it**

---

## ✨ Features

* 🔐 **End-to-end encryption**
* 📡 **gRPC-based communication**
* 🧩 **Modular architecture (client + node)**
* 🌐 **Peer-to-peer node discovery**
* 📦 **Streaming file transfer (no memory overload)**
* 👥 **Fine-grained access control via encrypted keys**

---

## 🧠 Core Concepts

### File Encryption

When a file is uploaded:

1. A random symmetric key (`K_file`) is generated
2. The file is encrypted using `K_file`
3. `K_file` is encrypted using the uploader’s public key

```text
encrypted_file = Encrypt(file, K_file)
encrypted_key  = Encrypt(K_file, user_public_key)
```

---

### Access Control

Access is managed by distributing encrypted versions of `K_file`.

Each authorized user gets:

```text
Encrypt(K_file, user_public_key)
```

This means:

* Files are encrypted **once**
* Sharing is done by adding new encrypted keys
* Nodes never see plaintext data

---

### File Structure

Files are streamed using a structured protocol:

* **FileHeader**

    * content hash
    * size
    * encrypted keys (access control)
* **FileData**

    * raw encrypted bytes

These are wrapped in a `FileChunk` using `oneof`:

* First message → header
* Remaining messages → file data

---

## 🏗 Architecture

```
iris/
 ├── proto/        # shared gRPC definitions
 ├── iris-client/  # CLI client
 └── iris-node/    # storage node
```

---

### Client

* CLI interface
* Handles encryption and decryption
* Communicates with nodes via gRPC

Example:

```bash
iris --upload file.txt
iris --download <content_hash>
```

---

### Node

* Stores encrypted files
* Manages peer connections
* Handles replication and retrieval
* Cannot decrypt stored data

---

## 🌐 Networking

### Node Discovery

Nodes discover each other using a **Join (Announce)** mechanism:

1. Node connects to a known peer
2. Sends its identity and address
3. Receives a list of known peers

---

### File Distribution

Iris uses a hybrid approach:

* Files are stored locally on upload
* Optional replication to a limited number of peers
* Other nodes fetch files **on demand**

---

## 🔌 gRPC Services

### Node ↔ Node

* `Retrieve` → stream file from another node
* `Store` → replicate file to another node
* `Ping` → health check
* `Join` → peer discovery

---

## 🔑 Data Model

Each file contains a list of encrypted keys:

```text
EncryptedKey {
  public_key
  fingerprint
  encrypted_key
}
```

* **public_key** → identifies the user
* **fingerprint** → short hash for fast lookup
* **encrypted_key** → encrypted `K_file`

---

## 🛠 Build

The project uses **Gradle (Kotlin DSL)**.

### Generate gRPC code

```bash
./gradlew build
```

Generated sources will appear in:

```
build/generated/source/proto/
```

---

## 🚧 Current Status

This is an early-stage project focused on:

* Core protocol design
* Encryption model
* Basic networking

Not yet implemented:

* Authentication
* Incentive mechanisms
* Advanced routing (DHT)
* Access revocation

---

## ⚠️ Limitations

* No guaranteed data persistence
* No protection against malicious nodes
* Revoking access is not fully enforced once keys are shared
* Network discovery is basic

---

## 🧭 Future Work

* Distributed hash table (DHT)
* Identity and authentication layer
* Smarter replication strategies
* Key rotation and revocation mechanisms
* Incentivized storage

---

## 📜 License

TBD

---

## 🧩 Philosophy

Iris is built around a simple idea:

> Nodes store data.
> Clients control access.

This separation ensures that:

* Storage is decentralized
* Privacy remains with the user

---
