import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TaskManager {
    private ConcurrentHashMap<UUID, Task> waitedTasks = new ConcurrentHashMap<>();
    private TaskExecutor executor = new TaskExecutor();

    public void addNewTask(Task task){
        waitedTasks.put(task.getId(), task);
    }

    public Collection<Task> getAllTasks(){
        return waitedTasks.values();
    }

    public List<Task> getTasksByStatus(TaskStatus status){
        Collection<Task> tasks =  getAllTasks();
        return tasks.stream()
                .filter((task)->task.getStatus().equals(status))
                .toList();
    }

    public void cancelTask(UUID id){
        if (waitedTasks.containsKey(id)){
            Task task = waitedTasks.get(id);
            task.cancel();
        }else {
            System.out.println("Задачи с данным id не обнаружено");
        }
    }

    public void turnOnAllTasks(){
        List<Task> tasks = getTasksByStatus(TaskStatus.CREATED);
        if (tasks.isEmpty()) {
            System.out.println("Нет задач для запуска");
            return;
        }
        executor.addTaskInQueue(tasks);
        executor.execute();
    }
    public void getResults(){

    }

    public void shutdownPool(){
        executor.shutdown();
    }
}
