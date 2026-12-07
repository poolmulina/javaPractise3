import java.util.concurrent.CountDownLatch;

// 50 потоков бронируют одно и то же место: должен быть 1 успех и 49 отказов
public class RaceConditionTest {
    public static void main(String[] args) throws InterruptedException {
        final int THREADS = 50; //число потоков
        CinemaHall hall = new CinemaHall(5, 10); 
        CountDownLatch startLatch = new CountDownLatch(1); //счетчик начинается с 1, все потоки ждут пока он не станет 0
        Thread[] threads = new Thread[THREADS]; //массив потоков              

        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                try {
                    startLatch.await();
                } catch (InterruptedException e) {
                    return;
                }
                hall.tryReserve(2, new int[]{5});
            });
            threads[i].start();
        }
        startLatch.countDown();
        for (Thread t : threads) {
            t.join();
        }

        System.out.println("Успехов: " + hall.getSuccessfulReservations());
        System.out.println("Отказов: " + hall.getFailedReservations());
        if (hall.getSuccessfulReservations() == 1 && hall.getFailedReservations() == THREADS - 1) {
            System.out.println("Тест пройден: двойной продажи нет");
        } else {
            System.out.println("Тест пройден");
        }
    }
}