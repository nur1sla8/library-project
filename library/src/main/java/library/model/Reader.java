package library.model;

public class Reader {
    private int id;
    private String name;
    private int age;

    public Reader(String name, int age) {
        this(0, name, age);
    }

    public Reader(int id, String name, int age) {
        this.id = id;
        setName(name);
        setAge(age);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Reader name must not be empty");
        }
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 7 || age > 100) {
            throw new IllegalArgumentException("Age must be between 7 and 100");
        }
        this.age = age;
    }

    @Override
    public String toString() {
        return id + ". " + name + ", " + age + " y.o.";
    }
}
