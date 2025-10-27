import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.*;

public class TaskExecutor {
    private ExecutorService pool = Executors.newFixedThreadPool(3);
    private PriorityBlockingQueue<Task> tasks = new PriorityBlockingQueue<>();

    public void addTaskInQueue(List<Task> tasks1){
        tasks.addAll(tasks1);
    }

    public void execute(){
        System.out.println("Запуск всех задач");
        while (!tasks.isEmpty()){
            try {
                Task task = tasks.take();
                pool.execute(task);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void shutdown(){
        System.out.println("Завершение работы пула");
        pool.shutdownNow();
    }
}
