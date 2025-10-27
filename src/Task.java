import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class Task implements Runnable, Comparable<Task>{
    private UUID id;
    private String name;
    private TaskType type;
    private TaskPriority priority;
    private TaskStatus status;
    private AtomicInteger progress;

    public Task(String name, TaskType type, TaskPriority priority) {
        id = UUID.randomUUID();
        this.name = name;
        this.type = type;
        this.priority = priority;
        this.status = TaskStatus.CREATED;
        this.progress = new AtomicInteger();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TaskType getType() {
        return type;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void run() {
        try {
            this.status = TaskStatus.RUNNING;
            switch (this.type) {
                case COMPUTE -> taskCompute();
                case IO -> taskIO();
                case DATA_PROCESSING -> taskDataProcessing();
            }
            status = TaskStatus.COMPLETED;
        } catch (Exception e) {
            status = TaskStatus.FAILED;
            e.printStackTrace();
        }
    }

    private void updateProgress(int value) {
        this.progress.set(value);
    }

    public void cancel() {
        if (getStatus() == TaskStatus.CREATED) {
            setStatus(TaskStatus.CANCELLED);
        }else {
            System.out.println("Отменить задачу невозможно ");
        }
    }

    public void taskCompute() {
        while (!Thread.currentThread().isInterrupted()) {
            BigInteger factorial = BigInteger.ONE;
            for (int i = 1; i < 1000; i++) {
                factorial = factorial.multiply(BigInteger.valueOf(i));
                if (i % 10 == 0) {
                    updateProgress(i / 10);
                }
            }
        }
    }

    public void taskIO() {
        Random random = new Random();
        int sizeOfFile = random.nextInt(100, 10_241); //Размер файла для сачивания 100 МБ - 10 ГБ
        int speed = random.nextInt(5, 21); //Скорость скачивания 5 - 20 МБ в секунду
        int sizeOfDownloadPath = 0; //Размер скачанной части
        try {
            while (sizeOfDownloadPath <= sizeOfFile && !Thread.currentThread().isInterrupted()) {
                sizeOfDownloadPath += speed;
                Thread.sleep(1000); //Засыпаем на 1 секунду, иммитация скачивания
                int progressPercent = (int) ((sizeOfDownloadPath * 100.0) / sizeOfFile);
                updateProgress(progressPercent);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void taskDataProcessing() {
        while (!Thread.currentThread().isInterrupted()) {
            Random random = new Random();
            List<Integer> list = new ArrayList<>();
            //Заполняем коллекцию значениями для сортировки
            for (int i = 0; i < 50_000_000; i++) {
                list.add(random.nextInt(300, 1000));
                if (i == 25_000_000) {
                    updateProgress(25);
                }
            }
            updateProgress(50);
            List<String> changedList = list.stream()
                    .filter((ele) -> ele % 3 == 0)
                    .filter((ele) -> ele >= 500)
                    .map((ele) -> "Element " + ele)
                    .toList();
            updateProgress(100);
        }
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", priority=" + priority +
                ", status=" + status +
                '}';
    }

    @Override
    public int compareTo(Task o) {
        return Integer.compare(o.priority.ordinal(), this.priority.ordinal());
    }
}
