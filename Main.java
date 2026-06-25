import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import com.sun.management.HotSpotDiagnosticMXBean;

public class Main {

    public static void main(String[] args) {

        Reader[] readers = new Reader[5];

        readers[0] = new Reader("Никогоров А. Г.", 8932, "ФВТ", "09.10.2003", "79004069241");
        readers[1] = new Reader("Доможиров М. Х.", 89139, "ФВТ", "11.11.2005", "79348999131");
        readers[2] = new Reader("Клилецкий Е. Р.", 281, "ИТ", "01.03.2004", "79002341454");
        readers[3] = new Reader("Корнеев В. А.", 1488, "КТ", "03.11.2006", "79134999113");
        readers[4] = new Reader("Кратян К. Р.", 991, "ФВТ", "01.12.2001", "79991304433");

        readers[0].takeBook(5);
        readers[3].takeBook("Вторая жизнь", "Последняя искра", "Неизвестный номер");
        readers[2].returnBook(6);
        readers[1].returnBook("Моя любимая фраза", "Сверху вниз", "Не одни");

        // Многопоточность для анализа потоков
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                readers[0].takeBook(1);
            }
        }, "Thread-TakeBook");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                readers[0].returnBook(1);
            }
        }, "Thread-ReturnBook");

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Создание дампа памяти
        createHeapDump("heapdump.hprof");
    }

    public static void createHeapDump(String fileName) {
        try {

            HotSpotDiagnosticMXBean bean =
                    ManagementFactory.newPlatformMXBeanProxy(
                            ManagementFactory.getPlatformMBeanServer(),
                            "com.sun.management:type=HotSpotDiagnostic",
                            HotSpotDiagnosticMXBean.class);

            bean.dumpHeap(fileName, true);

            System.out.println("Heap Dump успешно создан: " + fileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class Reader {

    private static final Logger logger = Logger.getLogger(Reader.class.getName());

    static {

        try {

            FileHandler fileHandler = new FileHandler("library.log", true);

            fileHandler.setFormatter(new SimpleFormatter());

            logger.addHandler(fileHandler);

            logger.setUseParentHandlers(true);

        } catch (IOException e) {

            e.printStackTrace();

        }

    }

    private String FIO;
    private int numidticket;
    private String facultet;
    private String dateofbirth;
    private String phoneNumber;

    public Reader(String FIO,
                  int numidticket,
                  String facultet,
                  String dateofbirth,
                  String phoneNumber) {

        this.FIO = FIO;
        this.numidticket = numidticket;
        this.facultet = facultet;
        this.dateofbirth = dateofbirth;
        this.phoneNumber = phoneNumber;

        logger.info("Создан читатель: " + FIO);
    }

    public void takeBook(int x) {

        logger.info(FIO + " взял " + x + " книг");

    }

    public void takeBook(String... bookName) {

        logger.info(FIO + " взял книги: " + Arrays.toString(bookName));

    }

    public void returnBook(int y) {

        logger.info(FIO + " вернул " + y + " книг");

    }

    public void returnBook(String... bookName) {

        logger.info(FIO + " вернул книги: " + Arrays.toString(bookName));

    }
}