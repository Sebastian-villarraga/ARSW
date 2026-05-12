package edu.eci.arsw.math;

///  <summary>
///  An implementation of the Bailey-Borwein-Plouffe formula for calculating hexadecimal
///  digits of pi.
///  https://en.wikipedia.org/wiki/Bailey%E2%80%93Borwein%E2%80%93Plouffe_formula
///  *** Translated from C# code: https://github.com/mmoroney/DigitsOfPi ***
///  </summary>
public class PiDigits {

    private static int DigitsPerSum = 8;
    private static double Epsilon = 1e-17;

    
    /**
     * Returns a range of hexadecimal digits of pi.
     * @param start The starting location of the range.
     * @param count The number of digits to return
     * @return An array containing the hexadecimal digits.
     */
    public static byte[] getDigits(int start, int count) {
        return getDigitsInternal(start, count, null);
    }

    static byte[] getDigitsForThread(int start, int count, PiDigitThread owner) {
        return getDigitsInternal(start, count, owner);
    }

    private static byte[] getDigitsInternal(int start, int count, PiDigitThread owner) {
        if (start < 0) {
            throw new RuntimeException("Invalid Interval");
        }

        if (count < 0) {
            throw new RuntimeException("Invalid Interval");
        }

        byte[] digits = new byte[count];
        double sum = 0;
        int currentStart = start;

        for (int i = 0; i < count; i++) {
            if (owner != null) {
                ExecutionControl.waitIfPaused();
            }

            if (i % DigitsPerSum == 0) {
                sum = 4 * sum(1, currentStart)
                        - 2 * sum(4, currentStart)
                        - sum(5, currentStart)
                        - sum(6, currentStart);

                currentStart += DigitsPerSum;
            }

            sum = 16 * (sum - Math.floor(sum));
            digits[i] = (byte) sum;

            if (owner != null) {
                owner.incrementDigitsProcessed();
            }
        }

        return digits;
    }

    /**
     * Returns a range of hexadecimal digits of pi, computed in parallel using N threads.
     * @param start The starting location of the range.
     * @param count The number of digits to return.
     * @param nThreads Number of threads to use.
     * @return An array containing the hexadecimal digits.
     */
    public static byte[] getDigits(int start, int count, int nThreads) {
        if (nThreads <= 0) {
            throw new IllegalArgumentException("Number of threads must be positive");
        }

        if (count == 0) {
            return new byte[0];
        }

        PiDigitThread[] threads = new PiDigitThread[nThreads];

        int baseCount = count / nThreads;
        int remainder = count % nThreads;
        int currentStart = start;

        for (int i = 0; i < nThreads; i++) {
            int segmentCount = baseCount + (i < remainder ? 1 : 0);
            if (segmentCount <= 0) {
                threads[i] = null;
                continue;
            }

            threads[i] = new PiDigitThread(currentStart, segmentCount);
            currentStart += segmentCount;
            threads[i].start();
        }

        // Ciclo de control: cada 5 segundos pausar, mostrar progreso y esperar ENTER.
        while (true) {
            boolean anyAlive = false;
            for (int i = 0; i < nThreads; i++) {
                PiDigitThread t = threads[i];
                if (t != null && t.isAlive()) {
                    anyAlive = true;
                    break;
                }
            }

            if (!anyAlive) {
                break;
            }

            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            ExecutionControl.requestPause();

            System.out.println("Estado de los hilos:");
            for (int i = 0; i < nThreads; i++) {
                PiDigitThread t = threads[i];
                if (t == null) {
                    continue;
                }
                System.out.println("Hilo " + i + " ha procesado " + t.getDigitsProcessed() + " digitos.");
            }

            System.out.println("Presione ENTER para continuar...");
            try {
                while (System.in.read() != '\n') {
                    // descartar hasta ENTER
                }
            } catch (java.io.IOException e) {
                // ignorar errores de entrada
            }

            ExecutionControl.resume();
        }

        byte[] result = new byte[count];
        int destPos = 0;

        for (int i = 0; i < nThreads; i++) {
            PiDigitThread t = threads[i];
            if (t == null) {
                continue;
            }
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            byte[] partial = t.getResult();
            System.arraycopy(partial, 0, result, destPos, partial.length);
            destPos += partial.length;
        }

        return result;
    }

    /// <summary>
    /// Returns the sum of 16^(n - k)/(8 * k + m) from 0 to k.
    /// </summary>
    /// <param name="m"></param>
    /// <param name="n"></param>
    /// <returns></returns>
    private static double sum(int m, int n) {
        double sum = 0;
        int d = m;
        int power = n;

        while (true) {
            double term;

            if (power > 0) {
                term = (double) hexExponentModulo(power, d) / d;
            } else {
                term = Math.pow(16, power) / d;
                if (term < Epsilon) {
                    break;
                }
            }

            sum += term;
            power--;
            d += 8;
        }

        return sum;
    }

    /// <summary>
    /// Return 16^p mod m.
    /// </summary>
    /// <param name="p"></param>
    /// <param name="m"></param>
    /// <returns></returns>
    private static int hexExponentModulo(int p, int m) {
        int power = 1;
        while (power * 2 <= p) {
            power *= 2;
        }

        int result = 1;

        while (power > 0) {
            if (p >= power) {
                result *= 16;
                result %= m;
                p -= power;
            }

            power /= 2;

            if (power > 0) {
                result *= result;
                result %= m;
            }
        }

        return result;
    }

}
