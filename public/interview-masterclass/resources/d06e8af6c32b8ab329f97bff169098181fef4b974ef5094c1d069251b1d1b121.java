import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;
import java.math.BigDecimal;
import java.time.Duration;

public class DesignLab {
    static void require(boolean ok) {
        if (!ok) throw new IllegalArgumentException();
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    static void expect(Class<? extends Exception> type, Runnable action) {
        try { action.run(); }
        catch (Exception e) {
            if (type.isInstance(e)) return;
            throw new AssertionError(e);
        }
        throw new AssertionError("Expected " + type);
    }
    // # TimerService
    static final class TimerService implements AutoCloseable {
        private final ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(2);
        TimerService() {
            timer.setRemoveOnCancelPolicy(true);
            timer.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        }
        ScheduledFuture<?> schedule(Runnable job, Duration delay, Duration repeat) {
            require(!delay.isNegative() && !repeat.isNegative());
            long d = delay.toNanos();
            return repeat.isZero() ? timer.schedule(job,d,TimeUnit.NANOSECONDS)
                : timer.scheduleWithFixedDelay(job,d,repeat.toNanos(),TimeUnit.NANOSECONDS);
        }
        public void close() { timer.close(); }
    }
    static void testTimerService() throws Exception {
        try (var t = new TimerService()) {
            var count = new CountDownLatch(2);
            var f = t.schedule(count::countDown, Duration.ZERO, Duration.ofMillis(2));
            check(count.await(3,TimeUnit.SECONDS) && f.cancel(false));
            var bad = t.schedule(() -> { throw new ArithmeticException(); },Duration.ZERO,Duration.ZERO);
            try { bad.get(); throw new AssertionError(); }
            catch (ExecutionException e) { check(e.getCause() instanceof ArithmeticException); }
        }
    }
    // # Pool
    static final class Pool implements AutoCloseable {
        private final ThreadPoolExecutor workers;
        Pool(int n, int capacity) {
            require(n>0 && capacity>0);
            workers = new ThreadPoolExecutor(n,n,0,TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(capacity), new ThreadPoolExecutor.AbortPolicy());
        }
        <T> Future<T> submit(Callable<T> job) { return workers.submit(job); }
        public void close() { workers.close(); }
    }
    static void testPool() throws Exception {
        var p = new Pool(1,1);
        var gate = new CountDownLatch(1);
        try (p) {
            var a = p.submit(() -> { gate.await(); return 1; });
            Future<Integer> b;
            try {
                b = p.submit(() -> 2);
                expect(RejectedExecutionException.class, () -> p.submit(() -> 3));
            } finally { gate.countDown(); }
            check(a.get()+b.get()==3);
        }
        expect(RejectedExecutionException.class, () -> p.submit(() -> 4));
    }
    // # Lru
    static final class Lru<K,V> {
        private final int limit;
        private final LinkedHashMap<K,V> items = new LinkedHashMap<>(16,.75f,true);
        Lru(int limit) { require(limit>0); this.limit=limit; }
        synchronized Optional<V> get(K key) {
            return Optional.ofNullable(items.get(Objects.requireNonNull(key)));
        }
        synchronized void put(K key,V value) {
            items.put(Objects.requireNonNull(key),Objects.requireNonNull(value));
            if (items.size()>limit) items.pollFirstEntry();
        }
    }
    static void testLru() {
        var c = new Lru<String,Integer>(2);
        c.put("A",1); c.put("B",2); check(c.get("A").orElseThrow()==1);
        c.put("C",3); check(c.get("B").isEmpty());
        c.put("A",4); check(c.get("A").orElseThrow()==4);
        expect(IllegalArgumentException.class, () -> new Lru<>(0));
    }
    // # CacheClient
    interface Node {
        Optional<String> read(String key);
        void write(String key,String value);
    }
    static final class MemoryNode implements Node {
        private final Map<String,String> data = new ConcurrentHashMap<>();
        public Optional<String> read(String k) { return Optional.ofNullable(data.get(k)); }
        public void write(String k,String v) { data.put(k,v); }
    }
    static final class CacheClient implements Node {
        private final List<Node> nodes;
        CacheClient(List<Node> nodes) {
            this.nodes=List.copyOf(nodes); require(!this.nodes.isEmpty());
        }
        private Node owner(String k) {
            return nodes.get(Math.floorMod(k.hashCode(), nodes.size()));
        }
        public Optional<String> read(String k) { return owner(k).read(k); }
        public void write(String k,String v) { owner(k).write(k,v); }
    }
    static void testCacheClient() {
        var x=new MemoryNode(); var y=new MemoryNode();
        var c=new CacheClient(List.of(x,y));
        c.write("A","1"); c.write("B","2");
        check(y.read("A").isPresent() && x.read("B").isPresent());
        check(c.read("A").orElseThrow().equals("1") && c.read("Z").isEmpty());
        expect(IllegalArgumentException.class, () -> new CacheClient(List.of()));
    }
    // # Bank
    record Transfer(String from,String to,long amount) {}
    static final class Bank {
        private final Map<String,Long> balances;
        private final Map<String,Transfer> journal=new HashMap<>();
        Bank(Map<String,Long> initial) {
            balances=new HashMap<>(Map.copyOf(initial));
            balances.values().forEach(v -> require(v>=0));
        }
        synchronized long balance(String id) {
            require(balances.containsKey(id)); return balances.get(id);
        }
        synchronized boolean post(String id,Transfer t) {
            require(id!=null && !id.isBlank() && t.amount>0 && !t.from.equals(t.to));
            if (journal.containsKey(id)) {
                require(journal.get(id).equals(t)); return false;
            }
            long source=balance(t.from);
            require(source>=t.amount);
            long target=Math.addExact(balance(t.to),t.amount);
            balances.put(t.from,source-t.amount);
            balances.put(t.to,target);
            journal.put(id,t);
            return true;
        }
    }
    static void testBank() throws Exception {
        var b=new Bank(Map.of("A",100L,"B",0L));
        var t=new Transfer("A","B",70);
        try(var e=Executors.newFixedThreadPool(2)) {
            var a=e.submit(() -> b.post("X",t));
            var d=e.submit(() -> b.post("X",t));
            check(a.get() ^ d.get());
        }
        expect(IllegalArgumentException.class, () -> b.post("Y",t));
        expect(IllegalArgumentException.class, () -> b.post("X",new Transfer("A","B",1)));
        check(b.balance("A")==30 && b.balance("B")==70);
    }
    // # Book
    record Order(long id,boolean buy,long price,long qty) {
        Order { require(id>0 && price>0 && qty>0); }
        Order withQty(long q) { return new Order(id,buy,price,q); }
    }
    static final class Book {
        private final TreeMap<Long,LinkedHashMap<Long,Order>> bids =
            new TreeMap<>(Comparator.reverseOrder()), asks = new TreeMap<>();
        private final Map<Long,Order> index=new HashMap<>();
        private TreeMap<Long,LinkedHashMap<Long,Order>> side(boolean buy) {
            return buy ? bids : asks;
        }
        synchronized Optional<Order> best(boolean buy) {
            var levels=side(buy);
            return levels.isEmpty()? Optional.empty():
                Optional.of(levels.firstEntry().getValue().firstEntry().getValue());
        }
        synchronized void add(Order o) {
            require(!index.containsKey(o.id));
            side(o.buy).computeIfAbsent(o.price,k -> new LinkedHashMap<>()).put(o.id,o);
            index.put(o.id,o);
        }
        synchronized boolean cancel(long id) {
            var o=index.remove(id);
            if(o==null) return false;
            var levels=side(o.buy);
            var queue=levels.get(o.price);
            queue.remove(id);
            if(queue.isEmpty()) levels.remove(o.price);
            return true;
        }
        synchronized void reduce(long id,long qty) {
            var o=index.get(id);
            require(o!=null && qty>0 && qty<=o.qty);
            if(qty==o.qty) { cancel(id); return; }
            var remaining=o.withQty(o.qty-qty);
            side(o.buy).get(o.price).put(id,remaining);
            index.put(id,remaining);
        }
    }
    static void testBook() {
        var b=new Book();
        b.add(new Order(1,true,98,1)); b.add(new Order(2,true,99,3));
        b.add(new Order(3,true,99,2)); b.reduce(2,1);
        check(b.best(true).orElseThrow().equals(new Order(2,true,99,2)));
        check(b.cancel(2) && !b.cancel(2) && b.best(true).orElseThrow().id==3);
    }
    // # Matcher
    record Fill(long maker,long taker,long price,long qty) {}
    static final class Matcher {
        private final Book book=new Book();
        private final Set<Long> seen=new HashSet<>();
        synchronized boolean cancel(long id) { return book.cancel(id); }
        synchronized List<Fill> submit(Order o) {
            require(seen.add(o.id));
            var fills=new ArrayList<Fill>();
            long left=o.qty;
            while(left>0) {
                var m=book.best(!o.buy).orElse(null);
                if(m==null || (o.buy ? m.price>o.price : m.price<o.price)) break;
                long q=Math.min(left,m.qty);
                fills.add(new Fill(m.id,o.id,m.price,q));
                book.reduce(m.id,q);
                left-=q;
            }
            if(left>0) book.add(o.withQty(left));
            return List.copyOf(fills);
        }
    }
    static void testMatcher() {
        var m=new Matcher();
        m.submit(new Order(1,false,100,3)); m.submit(new Order(2,false,101,4));
        check(m.submit(new Order(3,true,102,5)).equals(
            List.of(new Fill(1,3,100,3),new Fill(2,3,101,2))));
        check(m.submit(new Order(4,true,100,1)).isEmpty());
        check(m.submit(new Order(5,false,99,2)).equals(List.of(new Fill(4,5,100,1))));
        expect(IllegalArgumentException.class, () -> m.submit(new Order(3,true,100,1)));
    }
    // # Risk
    record Position(String symbol,long units) {}
    interface Scenario { BigDecimal change(String symbol); }
    static final class Risk {
        BigDecimal pnl(List<Position> positions, Scenario scenario) {
            BigDecimal total=BigDecimal.ZERO;
            for(var p:List.copyOf(positions)) {
                var delta=scenario.change(p.symbol);
                if(delta==null) throw new IllegalArgumentException(p.symbol);
                total=total.add(delta.multiply(BigDecimal.valueOf(p.units)));
            }
            return total;
        }
    }
    static void testRisk() {
        var r=new Risk();
        var positions=List.of(new Position("A",10),new Position("B",-2));
        Map<String,BigDecimal> changes=Map.of("A",new BigDecimal("-1.25"),"B",BigDecimal.ONE);
        check(r.pnl(positions,changes::get).compareTo(new BigDecimal("-14.50"))==0);
        expect(IllegalArgumentException.class, () -> r.pnl(positions,k -> null));
    }
    // # Batch
    interface Committer<T> {
        int checkpoint();
        void commit(int expected,List<T> chunk);
    }
    static final class Output<T> implements Committer<T> {
        private final List<T> rows=new ArrayList<>();
        public synchronized int checkpoint() { return rows.size(); }
        public synchronized void commit(int expected,List<T> chunk) {
            if(rows.size()!=expected) throw new ConcurrentModificationException();
            rows.addAll(List.copyOf(chunk));
        }
        synchronized List<T> snapshot() { return List.copyOf(rows); }
    }
    static final class Batch<T,R> {
        private final List<T> source;
        private final int size;
        Batch(List<T> source,int size) {
            require(size>0); this.source=List.copyOf(source); this.size=size;
        }
        void run(Function<T,R> transform,Committer<R> out) {
            int i=out.checkpoint();
            require(i>=0 && i<=source.size());
            while(i<source.size()) {
                int end=i+Math.min(size,source.size()-i);
                var results=source.subList(i,end).stream().map(transform).toList();
                out.commit(i,results);
                i=end;
            }
        }
    }
    static void testBatch() {
        var b=new Batch<Integer,Integer>(List.of(1,2,3,4,5),2);
        var out=new Output<Integer>();
        expect(ArithmeticException.class, () -> b.run(i -> {
            if(i==4) throw new ArithmeticException(); return i*i;
        },out));
        check(out.checkpoint()==2);
        b.run(i -> i*i,out);
        check(out.snapshot().equals(List.of(1,4,9,16,25)));
        expect(ConcurrentModificationException.class, () -> out.commit(0,List.of(6)));
    }
    // # Rules
    record Rule<T>(int priority,String name,Predicate<T> when,String decision) {
        Rule { Objects.requireNonNull(name); Objects.requireNonNull(when);
               Objects.requireNonNull(decision); }
    }
    static final class Rules<T> {
        private final List<Rule<T>> ordered;
        Rules(List<Rule<T>> rules) {
            ordered=rules.stream().sorted(Comparator.comparingInt(Rule::priority)).toList();
        }
        Optional<Rule<T>> evaluate(T fact) {
            Objects.requireNonNull(fact);
            return ordered.stream().filter(r -> r.when.test(fact)).findFirst();
        }
    }
    static void testRules() {
        var r=new Rules<Integer>(List.of(new Rule<>(2,"large",i -> i>=50,"review"),
            new Rule<>(1,"limit",i -> i>=100,"block")));
        check(r.evaluate(100).orElseThrow().decision.equals("block"));
        check(r.evaluate(50).orElseThrow().name.equals("large"));
        check(r.evaluate(49).isEmpty());
    }
    // # Events
    record Event(String id,String payload) {
        Event { require(!id.isBlank()); Objects.requireNonNull(payload); }
    }
    static final class Events {
        private final List<Consumer<Event>> handlers;
        private final Map<String,Event> seen=new HashMap<>();
        private final Map<String,Integer> next=new HashMap<>();
        private boolean busy;
        Events(List<Consumer<Event>> handlers) { this.handlers=List.copyOf(handlers); }
        synchronized boolean publish(Event event) {
            if(busy) throw new IllegalStateException("Recursive publish");
            var prev=seen.putIfAbsent(event.id,event);
            require(prev==null || prev.equals(event));
            int start=next.getOrDefault(event.id,0);
            if(prev!=null && start==handlers.size()) return false;
            busy=true;
            try {
                for(int i=start;i<handlers.size();i++) {
                    handlers.get(i).accept(event);
                    next.put(event.id,i+1);
                }
                return true;
            } finally { busy=false; }
        }
    }
    static void testEvents() {
        var calls=new AtomicInteger(); var attempts=new AtomicInteger();
        var bus=new Events(List.of(e -> calls.incrementAndGet(), e -> {
            if(attempts.incrementAndGet()==1) throw new IllegalStateException();
        }));
        var event=new Event("7","fill");
        expect(IllegalStateException.class, () -> bus.publish(event));
        check(bus.publish(event) && !bus.publish(event));
        check(calls.get()==1 && attempts.get()==2);
        expect(IllegalArgumentException.class, () -> bus.publish(new Event("7","other")));
    }
    public static void main(String[] args) throws Exception {
        testTimerService(); System.out.println("PASS  testTimerService");
        testPool(); System.out.println("PASS  testPool");
        testLru(); System.out.println("PASS  testLru");
        testCacheClient(); System.out.println("PASS  testCacheClient");
        testBank(); System.out.println("PASS  testBank");
        testBook(); System.out.println("PASS  testBook");
        testMatcher(); System.out.println("PASS  testMatcher");
        testRisk(); System.out.println("PASS  testRisk");
        testBatch(); System.out.println("PASS  testBatch");
        testRules(); System.out.println("PASS  testRules");
        testEvents(); System.out.println("PASS  testEvents");
    }
}
