import java.util.*;
import java.util.function.*;

public class Behavioral {
  // Chain of Responsibility
  static String chain(int qty) {
    List<IntFunction<String>> checks = List.of(
        q -> q <= 0 ? "Invalid" : "",
        q -> q > 100 ? "Over limit" : "");
    for (var check : checks) {
      String error = check.apply(qty);
      if (!error.isEmpty()) return error;
    }
    return "Accepted";
  }
  // Command
  record Book(List<String> ledger, String id) implements Runnable {
    public void run() { ledger.add(id); }
  }
  static String command() {
    var ledger = new ArrayList<String>();
    Queue<Runnable> jobs = new ArrayDeque<>();
    jobs.add(new Book(ledger, "T7"));
    jobs.remove().run();
    return ledger.get(0);
  }
  // Interpreter
  interface Rule { boolean test(int qty); }
  record Above(int min) implements Rule {
    public boolean test(int q) { return q > min; }
  }
  record And(Rule left, Rule right) implements Rule {
    public boolean test(int q) {
      return left.test(q) && right.test(q);
    }
  }
  static boolean interpret() {
    Rule rule = new And(new Above(0), q -> q <= 100);
    return rule.test(75);
  }
  // Iterator
  record Batch(List<String> ids) implements Iterable<String> {
    Batch { ids = List.copyOf(ids); }
    public Iterator<String> iterator() { return ids.iterator(); }
  }
  static String iterate() {
    var batch = new Batch(List.of("A","B"));
    var first = batch.iterator();
    first.next();
    return first.next() + batch.iterator().next();
  }
  // Mediator
  record Desk(IntPredicate risk, Consumer<Integer> book) {
    void submit(int q) {
      if (risk.test(q)) book.accept(q);
    }
  }
  static String mediate() {
    var fills = new ArrayList<Integer>();
    var desk = new Desk(q -> q > 0 && q <= 100, fills::add);
    desk.submit(150);
    desk.submit(75);
    return fills.toString();
  }
  // Memento
  static class Draft {
    private int qty = 10;
    private record Snapshot(int qty) {}
    Snapshot save() { return new Snapshot(qty); }
    void restore(Snapshot s) { qty = s.qty(); }
  }
  static int undo() {
    Draft d = new Draft();
    var saved = d.save();
    d.qty = 90;
    d.restore(saved);
    return d.qty;
  }
  // Observer
  static class Feed {
    final List<IntConsumer> listeners = new ArrayList<>();
    void publish(int price) {
      for (var listener : List.copyOf(listeners))
        listener.accept(price);
    }
  }
  static String observe() {
    var feed = new Feed();
    var log = new StringBuilder();
    feed.listeners.add(p -> log.append("UI ").append(p));
    feed.listeners.add(p -> log.append(" audit ").append(p));
    feed.publish(42);
    return log.toString();
  }
  // State
  enum Phase {
    NEW { Phase submit() { return SENT; } },
    SENT { Phase submit() {
      throw new IllegalStateException("Duplicate");
    }};
    abstract Phase submit();
  }
  static class Order {
    Phase phase = Phase.NEW;
    void submit() { phase = phase.submit(); }
  }
  static String state() {
    var order = new Order();
    order.submit();
    try { order.submit(); }
    catch (IllegalStateException e) { return e.getMessage(); }
    return "Unexpected";
  }
  // Strategy
  static int fee(int units, IntUnaryOperator policy) {
    return policy.applyAsInt(units);
  }
  static int strategy() {
    IntUnaryOperator flat = n -> 5;
    IntUnaryOperator perUnit = n -> n * 2;
    return fee(4, perUnit) - fee(4, flat);
  }
  // Template Method
  abstract static class Importer {
    final int run(String row) {
      int q = parse(row);
      if (q <= 0) throw new IllegalArgumentException();
      return q;
    }
    abstract int parse(String row);
  }
  static class Csv extends Importer {
    int parse(String row) {
      return Integer.parseInt(row.split(",")[1]);
    }
  }
  static int template() { return new Csv().run("T7,75"); }
  // Visitor
  interface Asset { int accept(Value v); }
  interface Value {
    int visit(Stock s);
    int visit(Bond b);
  }
  record Stock(int units) implements Asset {
    public int accept(Value v) { return v.visit(this); }
  }
  record Bond(int face) implements Asset {
    public int accept(Value v) { return v.visit(this); }
  }
  static class Exposure implements Value {
    public int visit(Stock s) { return s.units() * 10; }
    public int visit(Bond b) { return b.face(); }
  }
  static int visit() {
    Asset asset = new Stock(7);
    return asset.accept(new Exposure());
  }

  public static void main(String[] args) {
    Object[] actual = {chain(150), command(), interpret(), iterate(),
        mediate(), undo(), observe(), state(), strategy(), template(), visit()};
    Object[] expected = {"Over limit","T7",true,"BA","[75]",10,
        "UI 42 audit 42","Duplicate",3,75,70};
    if (!Arrays.equals(actual, expected) || !chain(100).equals("Accepted")
        || !chain(0).equals("Invalid") || new Bond(90).accept(new Exposure()) != 90)
      throw new AssertionError(Arrays.toString(actual));
    System.out.println(Arrays.toString(actual));
  }
}
