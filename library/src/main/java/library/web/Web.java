package library.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import library.dao.AuthorDao;
import library.dao.BookDao;
import library.dao.OrderDao;
import library.dao.ReaderDao;
import library.model.Author;
import library.model.Book;
import library.model.Order;
import library.model.Reader;
import library.service.PaymentService;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// The website. Uses only the JDK (no extra libraries). It calls the SAME DAO classes as the console menu.
public class Web {
    private static final BookDao bookDao = new BookDao();
    private static final AuthorDao authorDao = new AuthorDao();
    private static final ReaderDao readerDao = new ReaderDao();
    private static final OrderDao orderDao = new OrderDao();
    private static final PaymentService paymentService = new PaymentService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", Web::handle);
        server.start();
        System.out.println("Site is running: http://localhost:8080");
    }

    // ---------- routing ----------

    private static void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            Map<String, List<String>> p = new HashMap<>();
            parse(ex.getRequestURI().getRawQuery(), p);
            parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), p);

            switch (method + " " + path) {
                case "GET /" -> redirect(ex, "/books");
                case "GET /books" -> send(ex, 200, booksPage(first(p, "q"), null));
                case "POST /books/add" -> { addBook(p); redirect(ex, "/books"); }
                case "GET /readers" -> send(ex, 200, readersPage());
                case "POST /readers/add" -> { addReader(p); redirect(ex, "/readers"); }
                case "POST /orders" -> redirect(ex, "/pay?id=" + createOrder(p));
                case "GET /orders" -> send(ex, 200, ordersPage());
                case "GET /pay" -> send(ex, 200, payPage(Integer.parseInt(first(p, "id")), null));
                case "POST /pay" -> pay(ex, p);
                default -> send(ex, 404, layout("Not found", "<p>Page not found. <a href='/books'>Books</a></p>"));
            }
        } catch (IllegalArgumentException e) {      // bad input (validation)
            send(ex, 400, layout("Error", "<p class='err'>" + esc(e.getMessage()) + "</p><p><a href='javascript:history.back()'>Back</a></p>"));
        } catch (SQLException e) {                  // database problem
            send(ex, 500, layout("Error", "<p class='err'>Database error: " + esc(e.getMessage()) + "</p>"));
        }
    }

    // ---------- actions ----------

    private static void addBook(Map<String, List<String>> p) throws SQLException {
        Author author = new Author(first(p, "author"));
        Book book = new Book(first(p, "title"), toInt(first(p, "year")), toPrice(first(p, "price")), author);
        authorDao.findOrCreate(author);
        bookDao.add(book);
    }

    private static void addReader(Map<String, List<String>> p) throws SQLException {
        readerDao.add(new Reader(first(p, "name"), toInt(first(p, "age"))));
    }

    private static int createOrder(Map<String, List<String>> p) throws SQLException {
        List<Integer> bookIds = new ArrayList<>();
        for (String id : p.getOrDefault("book", List.of())) {
            bookIds.add(toInt(id));
        }
        return orderDao.create(toInt(first(p, "reader")), bookIds);
    }

    private static void pay(HttpExchange ex, Map<String, List<String>> p) throws IOException, SQLException {
        int id = toInt(first(p, "id"));
        try {
            paymentService.pay(id, first(p, "card"), first(p, "holder"));
            redirect(ex, "/orders");
        } catch (IllegalArgumentException e) {
            send(ex, 400, payPage(id, e.getMessage()));   // show the form again with the error
        }
    }

    // ---------- pages ----------

    private static String booksPage(String q, String error) throws SQLException {
        List<Book> books = q.isBlank() ? bookDao.findAll() : bookDao.searchByTitle(q);
        StringBuilder h = new StringBuilder();
        h.append("<h1>Books</h1>");
        h.append("<form method='get' action='/books' class='row'><input name='q' placeholder='Search by title' value='")
                .append(esc(q)).append("'><button>Search</button></form>");

        h.append("<form method='post' action='/orders'>");
        h.append("<table><tr><th></th><th>Title</th><th>Author</th><th>Year</th><th>Price</th></tr>");
        for (Book b : books) {
            h.append("<tr><td><input type='checkbox' name='book' value='").append(b.getId()).append("'></td><td>")
                    .append(esc(b.getTitle())).append("</td><td>").append(esc(b.getAuthor().getName())).append("</td><td>")
                    .append(b.getYear()).append("</td><td>$").append(b.getPrice().toPlainString()).append("</td></tr>");
        }
        h.append("</table>");
        if (books.isEmpty()) h.append("<p>Nothing found.</p>");
        h.append("<div class='row'><label>Buy as: <select name='reader'>");
        for (Reader r : readerDao.findAll()) {
            h.append("<option value='").append(r.getId()).append("'>").append(esc(r.getName())).append("</option>");
        }
        h.append("</select></label><button class='primary'>Order selected books</button></div></form>");

        h.append("<h2>Add a book</h2><form method='post' action='/books/add' class='row'>")
                .append("<input name='title' placeholder='Title' required>")
                .append("<input name='author' placeholder='Author' required>")
                .append("<input name='year' placeholder='Year' type='number' required>")
                .append("<input name='price' placeholder='Price, e.g. 9.99' required>")
                .append("<button>Add</button></form>");
        return layout("Books", h.toString());
    }

    private static String readersPage() throws SQLException {
        StringBuilder h = new StringBuilder("<h1>Readers</h1><table><tr><th>ID</th><th>Name</th><th>Age</th></tr>");
        for (Reader r : readerDao.findAll()) {
            h.append("<tr><td>").append(r.getId()).append("</td><td>").append(esc(r.getName()))
                    .append("</td><td>").append(r.getAge()).append("</td></tr>");
        }
        h.append("</table><h2>Add a reader</h2><form method='post' action='/readers/add' class='row'>")
                .append("<input name='name' placeholder='Name' required>")
                .append("<input name='age' placeholder='Age' type='number' required>")
                .append("<button>Add</button></form>");
        return layout("Readers", h.toString());
    }

    private static String ordersPage() throws SQLException {
        StringBuilder h = new StringBuilder("<h1>Orders</h1>");
        List<Order> orders = orderDao.findAll();
        if (orders.isEmpty()) h.append("<p>No orders yet. Choose books on the <a href='/books'>Books</a> page.</p>");
        else {
            h.append("<table><tr><th>#</th><th>Reader</th><th>Books</th><th>Total</th><th>Date</th><th>Status</th></tr>");
            for (Order o : orders) {
                h.append("<tr><td>").append(o.getId()).append("</td><td>").append(esc(o.getReaderName()))
                        .append("</td><td>").append(esc(o.getTitles())).append("</td><td>$")
                        .append(o.getTotal().toPlainString()).append("</td><td>").append(o.getCreatedAt()).append("</td><td>");
                if (o.isPaid()) h.append("<span class='ok'>PAID</span>");
                else h.append("<a href='/pay?id=").append(o.getId()).append("'>Pay now</a>");
                h.append("</td></tr>");
            }
            h.append("</table>");
        }
        return layout("Orders", h.toString());
    }

    private static String payPage(int orderId, String error) throws SQLException {
        Order o = orderDao.findById(orderId);
        if (o == null) throw new IllegalArgumentException("Order not found");
        StringBuilder h = new StringBuilder("<h1>Pay for order #" + o.getId() + "</h1>");
        h.append("<p>").append(esc(o.getReaderName())).append(": ").append(esc(o.getTitles()))
                .append("<br><b>Total: $").append(o.getTotal().toPlainString()).append("</b></p>");
        if (o.isPaid()) return layout("Pay", h.append("<p class='ok'>This order is already paid.</p>").toString());
        if (error != null) h.append("<p class='err'>").append(esc(error)).append("</p>");
        h.append("<form method='post' action='/pay' class='col'><input type='hidden' name='id' value='").append(o.getId()).append("'>")
                .append("<input name='holder' placeholder='Card holder' required>")
                .append("<input name='card' placeholder='Card number' inputmode='numeric' required>")
                .append("<button class='primary'>Pay $").append(o.getTotal().toPlainString()).append("</button></form>")
                .append("<p class='note'>Demo payment: no real money is charged. Test card: 4242 4242 4242 4242. ")
                .append("Only the last 4 digits are saved.</p>");
        return layout("Pay", h.toString());
    }

    private static String layout(String title, String body) {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>" + esc(title) + " - Library</title><style>"
                + "body{font-family:system-ui,sans-serif;max-width:860px;margin:0 auto;padding:16px;color:#1b2430}"
                + "nav{display:flex;gap:16px;padding-bottom:10px;border-bottom:2px solid #1B3A57;margin-bottom:8px}"
                + "nav b{color:#1B3A57;margin-right:auto}a{color:#2F5D8A}"
                + "table{border-collapse:collapse;width:100%;margin:10px 0}th,td{border:1px solid #c9d3de;padding:6px 8px;text-align:left}"
                + "th{background:#dce8f4}.row{display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin:10px 0}"
                + ".col{display:flex;flex-direction:column;gap:8px;max-width:340px}input,select,button{padding:7px;font-size:15px}"
                + ".primary{background:#1B3A57;color:#fff;border:0;border-radius:4px;cursor:pointer}"
                + ".err{color:#b00020;font-weight:600}.ok{color:#1b7a3d;font-weight:600}.note{color:#667;font-size:13px}"
                + "</style></head><body><nav><b>Library</b><a href='/books'>Books</a><a href='/readers'>Readers</a>"
                + "<a href='/orders'>Orders</a></nav>" + body + "</body></html>";
    }

    // ---------- helpers ----------

    private static void parse(String raw, Map<String, List<String>> out) {
        if (raw == null || raw.isEmpty()) return;
        for (String pair : raw.split("&")) {
            int i = pair.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? pair : pair.substring(0, i), StandardCharsets.UTF_8);
            String v = i < 0 ? "" : URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8);
            out.computeIfAbsent(k, x -> new ArrayList<>()).add(v);
        }
    }

    private static String first(Map<String, List<String>> p, String key) {
        List<String> v = p.get(key);
        return v == null || v.isEmpty() ? "" : v.get(0).trim();
    }

    private static int toInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("a number is required");
        }
    }

    private static BigDecimal toPrice(String s) {
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("a price like 9.99 is required");
        }
    }

    // escape user text so it cannot inject HTML/JS into the page
    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static void send(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static void redirect(HttpExchange ex, String to) throws IOException {
        ex.getResponseHeaders().set("Location", to);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
}
