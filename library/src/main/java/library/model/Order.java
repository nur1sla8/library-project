package library.model;

import java.math.BigDecimal;

public class Order {
    private final int id;
    private final String readerName;
    private final String createdAt;
    private final String status;      // NEW or PAID
    private final BigDecimal total;
    private final String titles;      // book titles, comma separated

    public Order(int id, String readerName, String createdAt, String status, BigDecimal total, String titles) {
        this.id = id;
        this.readerName = readerName;
        this.createdAt = createdAt;
        this.status = status;
        this.total = total;
        this.titles = titles;
    }

    public int getId() { return id; }
    public String getReaderName() { return readerName; }
    public String getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public String getTitles() { return titles; }
    public boolean isPaid() { return "PAID".equals(status); }
}
