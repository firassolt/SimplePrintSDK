package com.simpleprintsdk;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.HandlerThread;

import java.util.ArrayList;
import java.util.List;

public class CiontekPrinter {

    private static CiontekPrinter instance;
    private PosApiHelper posApiHelper;
    private String lastError;
    private List<Runnable> printQueue = new ArrayList<>();
    private HandlerThread handlerThread;
    private Handler handler;

    private CiontekPrinter() {
        posApiHelper = PosApiHelper.getInstance();
        handlerThread = new HandlerThread("CiontekPrinterThread");
        handlerThread.start();
        handler = new Handler(handlerThread.getLooper());
    }

    public static synchronized CiontekPrinter getInstance(Context context) {
        if (instance == null) {
            instance = new CiontekPrinter();
        }
        return instance;
    }

    public boolean printText(String text) {
        printQueue.add(() -> posApiHelper.PrintStr(text));
        return true;
    }

    public boolean printFormattedText(String text, PrintFormat format) {
        printQueue.add(() -> {
            byte zoom = (byte) (format.isBold ? 0x33 : 0x00);
            posApiHelper.PrintSetFont((byte) format.fontSize, (byte) format.fontSize, zoom);
            posApiHelper.PrintSetUnderline(format.isUnderlined ? 1 : 0);
            posApiHelper.PrintStr(text);
            // Reset to default
            posApiHelper.PrintSetFont((byte) 24, (byte) 24, (byte) 0x00);
            posApiHelper.PrintSetUnderline(0);
        });
        return true;
    }

    public boolean printImage(Bitmap image) {
        printQueue.add(() -> posApiHelper.PrintBmp(image));
        return true;
    }

    public boolean printBarcode(String content, BarcodeType type) {
        printQueue.add(() -> posApiHelper.PrintBarcode(content, 360, 120, type.name()));
        return true;
    }

    public boolean printQRCode(String content) {
        printQueue.add(() -> posApiHelper.PrintBarcode(content, 240, 240, "QR_CODE"));
        return true;
    }

    public boolean feedPaper(int lines) {
        printQueue.add(() -> posApiHelper.PrintStep(lines * 10)); // Assuming 10 steps per line
        return true;
    }

    public PrinterStatus getPrinterStatus() {
        int status = posApiHelper.PrintCheckStatus();
        switch (status) {
            case 0:
                return PrinterStatus.OK;
            case -1:
                return PrinterStatus.NO_PAPER;
            case -2:
                return PrinterStatus.OVERHEATED;
            case -3:
                return PrinterStatus.LOW_VOLTAGE;
            default:
                return PrinterStatus.UNKNOWN_ERROR;
        }
    }

    public String getLastError() {
        return lastError;
    }

    public boolean execute() {
        if (getPrinterStatus() != PrinterStatus.OK) {
            lastError = "Printer not ready: " + getPrinterStatus().name();
            return false;
        }

        handler.post(() -> {
            try {
                posApiHelper.PrintInit();
                for (Runnable job : printQueue) {
                    job.run();
                }
                int ret = posApiHelper.PrintStart();
                if (ret != 0) {
                    handlePrintError(ret);
                }
            } catch (Exception e) {
                lastError = e.getMessage();
            } finally {
                printQueue.clear();
            }
        });

        return true; // Asynchronous execution, so we return true immediately
    }

    private void handlePrintError(int errorCode) {
        switch (errorCode) {
            case -1:
                lastError = "No paper";
                break;
            case -2:
                lastError = "Printer too hot";
                break;
            case -3:
                lastError = "Low voltage";
                break;
            default:
                lastError = "Unknown print error: " + errorCode;
                break;
        }
    }
}
