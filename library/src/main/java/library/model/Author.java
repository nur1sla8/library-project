package library.model;

public class Author {
    private int id;
    private String name;

    public Author(String name) {
        this(0, name);
    }

    public Author(int id, String name) {
        this.id = id;
        setName(name);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Author name must not be empty");
        }
        this.name = name.trim();
    }

    @Override
    public String toString() {
        return name;
    }
}
