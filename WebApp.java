import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WebApp {
    static AttendanceManager manager = new AttendanceManager();

    public static void main(String[] args) throws IOException {
        manager.loadData();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", WebApp::home);
        server.createContext("/add", WebApp::add);
        server.createContext("/in", WebApp::markIn);
        server.createContext("/out", WebApp::markOut);
        server.start();
        System.out.println("Open http://localhost:8080 in your browser");
    }

    // ---------- Page ----------
    static void home(HttpExchange ex) throws IOException {
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        String msg = q.getOrDefault("msg", "");

        LocalDate today = LocalDate.now();
        int totalEmp = manager.getEmployees().size();
        int working = 0;
        int todayCount = 0;
        double todayHours = 0;
        for (AttendanceRecord r : manager.getRecords()) {
            if (r.getOutTime() == null) working++;
            if (r.getDate().equals(today)) {
                todayCount++;
                todayHours += r.getWorkingHours();
            }
        }
        String niceDate = today.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));

        StringBuilder h = new StringBuilder();
        h.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        h.append("<meta name='viewport' content='width=device-width, initial-scale=1'>");
        h.append("<title>Employee Attendance System</title><style>");
        h.append("*{box-sizing:border-box}");
        h.append("body{font-family:'Segoe UI',Arial,sans-serif;margin:0;color:#1f2540;");
        h.append("background:linear-gradient(135deg,#eef2ff 0%,#fdf2f8 50%,#ecfeff 100%);min-height:100vh}");
        h.append("header{background:linear-gradient(120deg,#1F3864,#6a3de8 55%,#00b4d8);color:#fff;");
        h.append("padding:26px 30px;display:flex;align-items:center;gap:16px;box-shadow:0 4px 18px rgba(106,61,232,.35)}");
        h.append(".logo{font-size:40px;background:rgba(255,255,255,.2);border-radius:16px;width:64px;height:64px;");
        h.append("display:flex;align-items:center;justify-content:center}");
        h.append("header h1{margin:0;font-size:26px;letter-spacing:.5px}");
        h.append("header p{margin:4px 0 0;opacity:.9;font-size:14px}");
        h.append(".wrap{max-width:1000px;margin:24px auto;padding:0 16px}");
        h.append(".stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:16px;margin-bottom:22px}");
        h.append(".stat{border-radius:16px;padding:18px;color:#fff;display:flex;align-items:center;gap:14px;");
        h.append("box-shadow:0 6px 16px rgba(0,0,0,.15);transition:transform .2s}");
        h.append(".stat:hover{transform:translateY(-4px)}");
        h.append(".s1{background:linear-gradient(135deg,#7c3aed,#a78bfa)}");
        h.append(".s2{background:linear-gradient(135deg,#059669,#34d399)}");
        h.append(".s3{background:linear-gradient(135deg,#ea580c,#fbbf24)}");
        h.append(".s4{background:linear-gradient(135deg,#db2777,#f472b6)}");
        h.append(".ico{font-size:34px}.num{font-size:28px;font-weight:700}.lbl{font-size:13px;opacity:.95}");
        h.append(".grid2{display:grid;grid-template-columns:1fr 1fr;gap:18px}");
        h.append("@media(max-width:760px){.grid2{grid-template-columns:1fr}}");
        h.append(".card{background:#fff;border-radius:16px;padding:20px;margin-bottom:20px;");
        h.append("box-shadow:0 4px 14px rgba(31,37,64,.1);border-top:5px solid #7c3aed}");
        h.append(".card.green{border-top-color:#10b981}.card.blue{border-top-color:#0ea5e9}.card.pink{border-top-color:#ec4899}");
        h.append("h2{margin:0 0 14px;font-size:18px;color:#1F3864}");
        h.append("input{width:100%;padding:11px 12px;margin:0 0 10px;border:2px solid #e4e7f5;border-radius:10px;font-size:14px;outline:none}");
        h.append("input:focus{border-color:#7c3aed;box-shadow:0 0 0 3px rgba(124,58,237,.15)}");
        h.append("button{width:100%;padding:11px;border:0;border-radius:10px;color:#fff;font-size:15px;font-weight:600;cursor:pointer;");
        h.append("background:linear-gradient(135deg,#7c3aed,#6366f1);transition:transform .15s,box-shadow .15s}");
        h.append("button:hover{transform:translateY(-2px);box-shadow:0 6px 14px rgba(0,0,0,.2)}");
        h.append("button.in{background:linear-gradient(135deg,#059669,#10b981)}");
        h.append("button.out{background:linear-gradient(135deg,#ea580c,#f59e0b)}");
        h.append(".twin{display:grid;grid-template-columns:1fr;gap:6px}");
        h.append(".msg{background:linear-gradient(90deg,#fef3c7,#fde68a);border-left:6px solid #f59e0b;");
        h.append("padding:13px 16px;border-radius:12px;margin-bottom:20px;font-weight:600}");
        h.append(".tbl{overflow-x:auto}table{width:100%;border-collapse:collapse;min-width:520px}");
        h.append("th{background:#f1f0ff;color:#4c3a9c;text-align:left;padding:11px;font-size:13px;text-transform:uppercase;letter-spacing:.5px}");
        h.append("td{padding:11px;border-bottom:1px solid #eef0fa;font-size:14px}tr:hover td{background:#faf8ff}");
        h.append(".av{display:inline-flex;width:32px;height:32px;border-radius:50%;align-items:center;justify-content:center;");
        h.append("color:#fff;font-weight:700;margin-right:8px;background:linear-gradient(135deg,#7c3aed,#ec4899)}");
        h.append(".pill{padding:4px 12px;border-radius:20px;font-size:12px;font-weight:700}");
        h.append(".work{background:#d1fae5;color:#047857}.done{background:#dbeafe;color:#1d4ed8}");
        h.append(".empty{text-align:center;color:#8a90b0;padding:18px}");
        h.append("footer{text-align:center;color:#6b7194;font-size:13px;padding:10px 0 26px}");
        h.append("</style></head><body>");

        h.append("<header><div class='logo'>&#128337;</div><div><h1>Employee Attendance System</h1>");
        h.append("<p>").append(esc(niceDate)).append("</p></div></header><div class='wrap'>");

        h.append("<div class='stats'>");
        h.append("<div class='stat s1'><div class='ico'>&#128101;</div><div><div class='num'>").append(totalEmp)
         .append("</div><div class='lbl'>Total Employees</div></div></div>");
        h.append("<div class='stat s2'><div class='ico'>&#9989;</div><div><div class='num'>").append(working)
         .append("</div><div class='lbl'>Currently Working</div></div></div>");
        h.append("<div class='stat s3'><div class='ico'>&#128197;</div><div><div class='num'>").append(todayCount)
         .append("</div><div class='lbl'>Today's Records</div></div></div>");
        h.append("<div class='stat s4'><div class='ico'>&#9201;</div><div><div class='num'>")
         .append(String.format("%.2f", todayHours)).append("</div><div class='lbl'>Hours Today</div></div></div>");
        h.append("</div>");

        if (!msg.isEmpty()) {
            h.append("<div class='msg'>&#128276; ").append(esc(msg)).append("</div>");
        }

        h.append("<div class='grid2'>");
        h.append("<div class='card'><h2>&#10133; Add Employee</h2><form method='post' action='/add'>");
        h.append("<input name='id' placeholder='Employee ID (number)' required>");
        h.append("<input name='name' placeholder='Full name' required>");
        h.append("<input name='dept' placeholder='Department' required>");
        h.append("<button>Add Employee</button></form></div>");

        h.append("<div class='card green'><h2>&#128338; Mark Attendance</h2><div class='twin'>");
        h.append("<form method='post' action='/in'><input name='id' placeholder='Employee ID' required>");
        h.append("<button class='in'>Mark In</button></form>");
        h.append("<form method='post' action='/out'><input name='id' placeholder='Employee ID' required>");
        h.append("<button class='out'>Mark Out</button></form>");
        h.append("</div></div></div>");

        h.append("<div class='card blue'><h2>&#128104;&#8205;&#128188; Employees</h2><div class='tbl'><table>");
        h.append("<tr><th>ID</th><th>Name</th><th>Department</th></tr>");
        if (manager.getEmployees().isEmpty()) {
            h.append("<tr><td colspan='3' class='empty'>No employees yet. Add one above.</td></tr>");
        }
        for (Employee e : manager.getEmployees()) {
            String nm = e.getname();
            String initial = nm.isEmpty() ? "?" : nm.substring(0, 1).toUpperCase();
            h.append("<tr><td>").append(e.getid()).append("</td><td><span class='av'>").append(esc(initial))
             .append("</span>").append(esc(nm)).append("</td><td>").append(esc(e.getDepartment())).append("</td></tr>");
        }
        h.append("</table></div></div>");

        h.append("<div class='card pink'><h2>&#128203; Attendance Records</h2><div class='tbl'><table>");
        h.append("<tr><th>ID</th><th>Name</th><th>Date</th><th>In</th><th>Out</th><th>Hours</th><th>Status</th></tr>");
        if (manager.getRecords().isEmpty()) {
            h.append("<tr><td colspan='7' class='empty'>No attendance records yet.</td></tr>");
        }
        for (AttendanceRecord r : manager.getRecords()) {
            Employee e = manager.findEmployee(r.getEmployeeId());
            String name = (e == null) ? "-" : e.getname();
            boolean open = (r.getOutTime() == null);
            String out = open ? "-" : r.getOutTime().withNano(0).toString();
            String status = open ? "<span class='pill work'>Working</span>" : "<span class='pill done'>Completed</span>";
            h.append("<tr><td>").append(r.getEmployeeId()).append("</td><td>").append(esc(name))
             .append("</td><td>").append(r.getDate()).append("</td><td>").append(r.getInTime().withNano(0))
             .append("</td><td>").append(out).append("</td><td>")
             .append(String.format("%.2f", r.getWorkingHours())).append("</td><td>").append(status).append("</td></tr>");
        }
        h.append("</table></div></div>");

        h.append("<footer>Built with Java by S. Buvaneshwari</footer></div></body></html>");

        byte[] body = h.toString().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    // ---------- Actions ----------
    static void add(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { redirect(ex, ""); return; }
        Map<String, String> f = readForm(ex);
        try {
            int id = Integer.parseInt(f.getOrDefault("id", "").trim());
            String name = f.getOrDefault("name", "").trim().replace(",", " ");
            String dept = f.getOrDefault("dept", "").trim().replace(",", " ");
            if (name.isEmpty() || dept.isEmpty()) {
                redirect(ex, "Name and department are required.");
            } else if (manager.findEmployee(id) != null) {
                redirect(ex, "ID " + id + " already exists. Use a different ID.");
            } else {
                manager.addEmployee(new Employee(id, name, dept));
                redirect(ex, "Employee added: " + name);
            }
        } catch (NumberFormatException e) {
            redirect(ex, "ID must be a number.");
        }
    }

    static void markIn(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { redirect(ex, ""); return; }
        try {
            int id = Integer.parseInt(readForm(ex).getOrDefault("id", "").trim());
            if (manager.findEmployee(id) == null) {
                redirect(ex, "Employee not found.");
            } else if (manager.hasOpenRecord(id)) {
                redirect(ex, "Already marked in. Please mark out first.");
            } else {
                manager.markIn(id);
                redirect(ex, "In-time marked for ID " + id);
            }
        } catch (NumberFormatException e) {
            redirect(ex, "ID must be a number.");
        }
    }

    static void markOut(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { redirect(ex, ""); return; }
        try {
            int id = Integer.parseInt(readForm(ex).getOrDefault("id", "").trim());
            if (!manager.hasOpenRecord(id)) {
                redirect(ex, "No open attendance found for ID " + id);
            } else {
                manager.markOut(id);
                redirect(ex, "Out-time marked for ID " + id);
            }
        } catch (NumberFormatException e) {
            redirect(ex, "ID must be a number.");
        }
    }

    // ---------- Helpers ----------
    static Map<String, String> readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parse(body);
    }

    static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String pair : s.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            m.put(k, v);
        }
        return m;
    }

    static void redirect(HttpExchange ex, String msg) throws IOException {
        ex.getResponseHeaders().set("Location", "/?msg=" + URLEncoder.encode(msg, StandardCharsets.UTF_8));
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}