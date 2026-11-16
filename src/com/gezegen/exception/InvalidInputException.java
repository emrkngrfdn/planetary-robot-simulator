package com.gezegen.exception;

/**
 * Harita veya komut dosyası okunurken karşılaşılan biçim veya kural hatalarını bildirir.
 */
public class InvalidInputException extends Exception {

    private final String fileName;
    private final int lineNumber;

    public InvalidInputException(String fileName, int lineNumber, String reason) {
        super(String.format("Hata [%s, satır %d]: %s", fileName, lineNumber, reason));
        this.fileName = fileName;
        this.lineNumber = lineNumber;
    }

    public String getFileName() {
        return fileName;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
