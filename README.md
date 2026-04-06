# AES File Encryption/Decryption (Java)

Project nay duoc to chuc theo cau truc module ro rang va co GUI Swing cho gui/nhan file.

Crypto core dang dung cac thuat toan tu cai dat:
- AES block cipher (ho tro key 128, 192, 256 bit)
- CTR mode (ma hoa stream)
- SHA-256
- HMAC-SHA256
- PBKDF2-HMAC-SHA256

## Cau truc thu muc

- pom.xml
- src/main/java/com/csat/aes/app/Main.java
- src/main/java/com/csat/aes/app/SwingMain.java
- src/main/java/com/csat/aes/cli/CliArguments.java
- src/main/java/com/csat/aes/config/CryptoParameters.java
- src/main/java/com/csat/aes/crypto/AesFileCryptor.java
- src/main/java/com/csat/aes/crypto/AuthenticationException.java
- src/main/java/com/csat/aes/crypto/PasswordBasedKeyDeriver.java
- src/main/java/com/csat/aes/io/EncryptedFileHeaderCodec.java
- src/main/java/com/csat/aes/model/EncryptedFileHeader.java
- src/main/java/com/csat/aes/alg/AesBlockCipher.java
- src/main/java/com/csat/aes/alg/AesCtrTransformer.java
- src/main/java/com/csat/aes/alg/Sha256Digest.java
- src/main/java/com/csat/aes/alg/HmacSha256.java
- src/main/java/com/csat/aes/alg/Pbkdf2HmacSha256.java
- src/main/java/com/csat/aes/alg/EntropyGenerator.java
- src/main/java/com/csat/aes/alg/ConstantTime.java
- src/main/java/com/csat/aes/transfer/FileTransferSender.java
- src/main/java/com/csat/aes/transfer/FileTransferReceiver.java

## Build

Neu da cai Maven:

mvn clean package

Neu chua co Maven, co the build bang javac:

New-Item -ItemType Directory -Path target/classes -Force | Out-Null
$files = Get-ChildItem -Path src/main/java -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac --release 21 -d target/classes $files

## Chay CLI

Encrypt (mac dinh AES-256):

java -cp target/classes com.csat.aes.app.Main encrypt <inputFile> <encryptedFile> <password>

Encrypt voi key-size tuy chon:

java -cp target/classes com.csat.aes.app.Main encrypt <inputFile> <encryptedFile> <password> <128|192|256>

Decrypt:

java -cp target/classes com.csat.aes.app.Main decrypt <encryptedFile> <outputFile> <password>

Luu y: decrypt se doc key-size tu header cua file ma hoa, ban khong can nhap lai 128/192/256.

## Chay giao dien Swing

java -cp target/classes com.csat.aes.app.SwingMain

Tab Gui file:
- Nhap host va port may nhan
- Chon file can gui
- Nhap mat khau
- Chon do dai khoa AES: 128, 192 hoac 256
- Bam Ma hoa va Gui

Tab Nhan file:
- Nhap port lang nghe
- Chon thu muc luu file
- Nhap mat khau
- Bam Lang nghe va Nhan 1 file

## Bao mat

- Hai may phai thong nhat truoc mat khau.
- Khong gui mat khau cung kenh voi file da ma hoa.
- He thong dung Encrypt-then-MAC, neu file bi sua doi se bao loi.
- EntropyGenerator la bo tao so gia ngau nhien tu cai dat de phu hop yeu cau khong dung thu vien crypto co san.
- Neu trien khai production, nen uu tien crypto library da duoc kiem chung rong rai.
