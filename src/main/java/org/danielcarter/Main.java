package org.danielcarter;

import java.io.Reader;
import java.io.Writer;
// import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
// import java.io.IOException;
import java.nio.file.Files;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.rmi.server.ExportException;
import java.util.ArrayList;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

public class Main {

    public static class Todo {

        public int id;
        public boolean done;
        public String title;

        // public Todo() {}

        public Todo(int id, boolean done, String title) {
            this.id = id;
            this.done = done;
            this.title = title;
        }
    }

    // private static final int INITIAL_ARRAYLIST_CAPACITY = 20;
    public static ArrayList<Todo> Todos; // = new ArrayList<>(INITIAL_ARRAYLIST_CAPACITY);

    static void main(String[] args) {

        if (args.length == 1 && Objects.equals(args[0], "list")) {
            listTodos();
        } else if (args.length == 2 && Objects.equals(args[0], "add")) {
            addTodo(args);
        } else if (args.length == 3 && Objects.equals(args[0], "edit")) {
            editTodo(args);
        } else if (args.length == 2 && Objects.equals(args[0], "done")) {
            doneTodo(args);
        } else if (args.length == 2 && Objects.equals(args[0], "delete")) {
            deleteTodo(args);
        } else if (args.length == 1 && Objects.equals(args[0], "clear")) {
            clearTodos();
        }
    }

    static void loadTodos() {

        Gson gson = new Gson();
        Type todoArrayListType = new TypeToken<ArrayList<Todo>>(){}.getType();

        try (Reader reader = new FileReader("todo.json")) {
            Todos = gson.fromJson(reader, todoArrayListType);
        } catch (Exception e) {
            System.err.println("Exception: " + e);
        }

    }

    static void saveTodos() {

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (Writer writer = new FileWriter("todo.json")) {
            gson.toJson(Todos, writer);
        } catch (Exception e) {
            System.err.println("Exception: " + e);
        }
    }

    static void listTodos() {

        loadTodos();

        for (Todo todo : Todos) {
            System.out.println(todo.id + ", " + todo.done + ", " + todo.title);
        }
    }

    static int getNextId () {

        int max_id = 0;

        for (Todo todo : Todos) {
            if (max_id < todo.id) {
                max_id = todo.id;
            }
        }
        return 1 + max_id;
    }

    static void addTodo(String[] args) {

        loadTodos();

        int next_id = getNextId();
        Todos.add(new Todo(next_id, false, args[1]));

        saveTodos();
    }

    static void editTodo(String[] args) {

        loadTodos();

        int id = Integer.parseInt(args[1]);
        String title = args[2];

        for (Todo todo : Todos) {
            if (todo.id == id) {
                todo.title = title;
                break;
            }
        }

        saveTodos();

    }

    static void doneTodo(String[] args) {

        loadTodos();

        int id = Integer.parseInt(args[1]);

        for (Todo todo : Todos) {
            if (todo.id == id) {
                todo.done = !todo.done;
                break;
            }
        }

        saveTodos();

    }

    static void deleteTodo(String[] args) {

        int id = Integer.parseInt(args[1]);
        int index = -1;

        loadTodos();

        for (int i = 0; i < Todos.size(); i++) {
            if (Todos.get(i).id == id) {
                index = i;
                break;
            }
        }

        if (index >= 0) {
            Todos.remove(index);
            saveTodos();
        }

    }

    static void clearTodos() {

        try {
            Files.delete(Path.of("todo.json"));
        } catch (Exception e) {
            System.err.println(e);
        }
    }

}
