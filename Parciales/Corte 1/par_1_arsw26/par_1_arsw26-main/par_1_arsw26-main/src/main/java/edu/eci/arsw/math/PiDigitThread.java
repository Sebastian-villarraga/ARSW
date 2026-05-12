package edu.eci.arsw.math;

public class PiDigitThread extends Thread {
    private final int start;
    private final int count;
    private byte[] result;
    private volatile int digitsProcessed;

    public PiDigitThread(int start, int count) {
        this.start = start;
        this.count = count;
        this.result = new byte[count];
        this.digitsProcessed = 0;
    }

    @Override
    public void run() {
        byte[] digits = PiDigits.getDigitsForThread(start, count, this);
        System.arraycopy(digits, 0, result, 0, count);
    }

    void incrementDigitsProcessed() {
        digitsProcessed++;
    }

    public byte[] getResult() {
        return result;
    }

    public int getDigitsProcessed() {
        return digitsProcessed;
    }
}
