public class Main {

    //РЕСУРС 1
    static class Resource1 {
        // логічний семафор (true = ресурс зайнятий)
        private boolean busy = false;

        // synchronized → тільки один потік може виконувати метод
        public synchronized void use(int procId) {
            try {
                // якщо ресурс зайнятий → потік переходить у wait
                while (busy) {
                    System.out.println("Процес " + procId + " чекає ресурс 1");
                    wait(); // відпускає блокування і чекає
                }

                // захоплення ресурсу
                busy = true;

                System.out.println("Процес " + procId + " використовує ресурс 1");

                // імітація роботи з ресурсом
                Thread.sleep(100);

                // звільнення ресурсу
                busy = false;

                // повідомляємо інші потоки, що ресурс вільний
                notifyAll();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    //РЕСУРС 2 
    static class Resource2 {
        private boolean busy = false;

        public synchronized void use(int procId) {
            try {
                while (busy) {
                    System.out.println("Процес " + procId + " чекає ресурс 2");
                    wait();
                }

                busy = true;

                System.out.println("Процес " + procId + " використовує ресурс 2");

                Thread.sleep(100);

                busy = false;

                notifyAll();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    //  ПРОЦЕС 1 
    // використовує тільки ресурс 1
    static class Proc1 implements Runnable {
        private Resource1 r1;

        public Proc1(Resource1 r1) {
            this.r1 = r1;
            new Thread(this, "P1").start(); // запуск потоку
        }

        public void run() {
            for (int i = 0; i < 5; i++) {
                r1.use(1); // доступ до ресурсу 1

                // невелика пауза для перемішування потоків
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        }
    }

    // ПРОЦЕС 2 
    // використовує тільки ресурс 2
    static class Proc2 implements Runnable {
        private Resource2 r2;

        public Proc2(Resource2 r2) {
            this.r2 = r2;
            new Thread(this, "P2").start();
        }

        public void run() {
            for (int i = 0; i < 5; i++) {
                r2.use(2);

                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        }
    }

    // ПРОЦЕС 3 
    // використовує ресурси по черзі: 1 → 2
    static class Proc3 implements Runnable {
        private Resource1 r1;
        private Resource2 r2;

        public Proc3(Resource1 r1, Resource2 r2) {
            this.r1 = r1;
            this.r2 = r2;
            new Thread(this, "P3").start();
        }

        public void run() {
            for (int i = 0; i < 5; i++) {

                // спочатку ресурс 1
                r1.use(3);

                // потім ресурс 2
                r2.use(3);

                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        }
    }

    //  MAIN
    public static void main(String[] args) {

        // створення спільних ресурсів
        Resource1 r1 = new Resource1();
        Resource2 r2 = new Resource2();

        // створення процесів (потоків)
        new Proc1(r1);        // P1 → ресурс 1
        new Proc2(r2);        // P2 → ресурс 2
        new Proc3(r1, r2);    // P3 → 1 → 2
    }
}