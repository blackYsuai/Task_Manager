import java.util.*;

public class Main {
    final static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        TaskManager taskManager = new TaskManager();
        while (true) {
            menu();
            System.out.print("Выберите действие: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); //Очищаем буфер после nextInt
            switch (choice) {
                case 1:
                    addTask(taskManager);
                    break;
                case 2:
                    runningAllTasks(taskManager);
                    break;
                case 3:
                    lookAllTasks(taskManager);
                    break;
                case 4:
                    cancelTaskById(taskManager);
                    break;
                case 5:
                    lookAllTasksByStatus(taskManager);
                    break;
                case 6:
                    taskManager.shutdownPool();
                    return;
                default:
                    System.out.println("Данного выбора не существует\nВыберите что-то из данного списка");
            }
        }

    }

    public static void menu() {
        System.out.println("1. Создать задачу");
        System.out.println("2. Запустить все задачи");
        System.out.println("3. Посмотреть список задач");
        System.out.println("4. Отменить задачу");
        System.out.println("5. Посмотреть список задач по статусу");
        System.out.println("6. Выход");
    }

    public static void addTask(TaskManager taskManager) {
        //Ввод имени для задачи
        String type; //Тип задания
        String typeOfPriority;
        TaskType taskType;
        TaskPriority taskPriority;
        int numberOfTypeOfTask;
        int numberOfTypeOfPriority;
        System.out.print("Введите имя задачи: ");
        String nameOfTask = scanner.nextLine();
        //Проверям что пользователь ввел правильные данные
        while (true) {
            if (nameOfTask.isBlank()) {
                System.out.print("Вы ввели некоректные данные" +
                        "\nВведите имя задачи: ");
                nameOfTask = scanner.nextLine();
            } else {
                break;
            }
        }

        //Выбор типа задачи
        System.out.println("Выберите тип задачи: ");
        System.out.println("1 - Compute (Вычислительная- вычисление факториала числа 100 в цикле)");//Над вычислительной надо еще подумать возможно перебор паролей
        System.out.println("2 - IO (Имитация ввода-вывода)");//Скачивание большого файла из интернета весом 1ГБ
        System.out.println("3 - Data_Processing (Обработка данных)"); //Фильтрация коллекции на 1 млн элементов
        System.out.print("Ваш выбор: ");
        type = scanner.nextLine();
        //Проверям что пользователь ввел правильные данные
        while (true) {
            if (!isNumeric(type)) {
                System.out.print("Вы ввели некоректные данные" +
                        "\nВыберите тип задачи: ");
                type = scanner.nextLine();
            } else {
                numberOfTypeOfTask = Integer.parseInt(type);
                if (numberOfTypeOfTask == 1) {
                    taskType = TaskType.COMPUTE;
                    break;
                } else if (numberOfTypeOfTask == 2) {
                    taskType = TaskType.IO;
                    break;
                } else if (numberOfTypeOfTask == 3) {
                    taskType = TaskType.DATA_PROCESSING;
                    break;
                } else {
                    System.out.print("Вы ввели некоректные данные" +
                            "\nВыберите тип задачи: ");
                    type = scanner.nextLine();
                }
            }
        }

        //Выбор приоритета
        System.out.println("Выберите приоритет: ");
        System.out.println("1 - HIGH");//Задачи с данным приоритетом добавляются первыми в очередь
        System.out.println("2 - MEDIUM");//Задачи с данным приоритетом добавляются вторыми в очередь
        System.out.println("3 - LOW"); //Задачи с данным приоритетом добавляются последними в очередь
        System.out.print("Ваш выбор: ");
        typeOfPriority = scanner.nextLine();
        while (true) {
            if (!isNumeric(typeOfPriority)) {
                System.out.print("Вы ввели некоректные данные" +
                        "\nВыберите приоритет: ");
                typeOfPriority = scanner.nextLine();
            } else {
                numberOfTypeOfPriority = Integer.parseInt(typeOfPriority);
                if (numberOfTypeOfPriority == 1) {
                    taskPriority = TaskPriority.HIGH;
                    break;
                } else if (numberOfTypeOfPriority == 2) {
                    taskPriority = TaskPriority.MEDIUM;
                    break;
                } else if (numberOfTypeOfPriority == 3) {
                    taskPriority = TaskPriority.LOW;
                    break;
                } else {
                    System.out.print("Вы ввели некоректные данные" +
                            "\nВыберите приоритет: ");
                    typeOfPriority = scanner.nextLine();
                }
            }
        }
        //Добавляем наше задание в очередь
        Task task = new Task(nameOfTask, taskType, taskPriority);
        taskManager.addNewTask(task);
        System.out.println("Задача добавлена: " + task);
    }

    public static boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            double d = Integer.parseInt(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    public static void lookAllTasks(TaskManager taskManager) {
        Collection<Task> tasks = taskManager.getAllTasks();
        System.out.println("Все задачи ");
        for (Task task : tasks) {
            System.out.println(task);
        }
    }

    public static void cancelTaskById(TaskManager taskManager){
        System.out.print("Введите id:");
        String Id = scanner.nextLine();
        try {
            UUID uuid = UUID.fromString(Id);
            taskManager.cancelTask(uuid);
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректный формат UUID");
        }

    }

    public static void lookAllTasksByStatus(TaskManager taskManager) {
        String nameOfStatus;
        List<Task> tasks = new ArrayList<>();
        do {
            System.out.print("Введите статус задания (CREATED, RUNNING, COMPLETED, FAILED, CANCELLED): ");
            nameOfStatus = scanner.nextLine();
            switch (nameOfStatus) {
                case "CREATED":
                    tasks = taskManager.getTasksByStatus(TaskStatus.CREATED);
                    break;
                case "RUNNING":
                    tasks = taskManager.getTasksByStatus(TaskStatus.RUNNING);
                    break;
                case "COMPLETED":
                    tasks = taskManager.getTasksByStatus(TaskStatus.COMPLETED);
                    break;
                case "FAILED":
                    tasks = taskManager.getTasksByStatus(TaskStatus.FAILED);
                    break;
                case "CANCELLED":
                    tasks = taskManager.getTasksByStatus(TaskStatus.CANCELLED);
                    break;
                default:
                    System.out.println("Неправельный ввод");
            }
        } while (!nameOfStatus.equals("CREATED") && !nameOfStatus.equals("RUNNING") && !nameOfStatus.equals("COMPLETED")
                && !nameOfStatus.equals("FAILED") && !nameOfStatus.equals("CANCELLED"));

        System.out.println("Все задания по статусу " + nameOfStatus);
        if (tasks.isEmpty()) {
            System.out.println("Задания отсутвуют");
        } else {
            tasks.forEach((System.out::println));
        }
    }

    public static void runningAllTasks (TaskManager taskManager){
        taskManager.turnOnAllTasks();
    }
}