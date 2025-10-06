# SimplePrintSDK

A simplified Android SDK for the Ciontek CS30 Pro POS terminal printer.

## Description

This SDK is a wrapper around the original Ciontek SDK, providing a much simpler and more intuitive API for printing text, barcodes, and QR codes. It is designed to be easily integrated into third-party Android applications.

## Features

*   Print plain text.
*   Print formatted text (bold, underline, font size).
*   Print images.
*   Print barcodes (CODE_128, CODE_39, EAN_8, ITF).
*   Print QR codes.
*   Feed paper.
*   Check printer status.

## How to Build

To build the SDK, you can use the following command:

```bash
./gradlew build
```

## How to Use

To use the SDK in your Android project, you first need to add it as a dependency. Then, you can get an instance of the `CiontekPrinter` and use its methods to print:

```java
// Get an instance of the printer
CiontekPrinter printer = CiontekPrinter.getInstance(context);

// Print text
printer.printText("Hello, World!\n");

// Print a QR code
printer.printQRCode("https://www.google.com");

// Execute the print jobs
printer.execute();
```
```