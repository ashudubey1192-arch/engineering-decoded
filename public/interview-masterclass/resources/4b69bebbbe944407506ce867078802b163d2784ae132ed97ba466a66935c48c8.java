import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.function.*;

public class Designs {
    static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
    static String id(String s) {
        require(s != null && !s.isBlank(), "missing identifier");
        return s;
    }
    static void positive(long n) { require(n > 0, "expected positive value"); }

    record Ticket(String plate, int bay, long minute) {}
    static class Parking {
        final TreeSet<Integer> free = new TreeSet<>();
        final Map<String,Ticket> active = new HashMap<>();
        final long hourly;
        Parking(int bays, long rate) {
            positive(bays); positive(rate); hourly = rate;
            for (int i=0; i<bays; i++) free.add(i);
        }
        public synchronized Ticket enter(String plate, long minute) {
            require(minute>=0 && !active.containsKey(id(plate)), "invalid entry");
            require(!free.isEmpty(), "full");
            var t = new Ticket(plate, free.pollFirst(), minute);
            active.put(plate,t);
            return t;
        }
        public synchronized long exit(String plate, long minute) {
            var t = active.get(plate);
            require(t!=null && minute>=t.minute(), "invalid exit");
            long fee = Math.multiplyExact(hourly, 1 + Math.max(0,minute-t.minute()-1)/60);
            active.remove(plate);
            free.add(t.bay());
            return fee;
        }
    }

    record Car(int floor, boolean open) {}
    static class Elevator {
        final int top;
        int floor;
        boolean open;
        final LinkedHashSet<Integer> stops = new LinkedHashSet<>();
        Elevator(int top) { positive(top); this.top=top; }
        public synchronized void request(int target) {
            require(target>=0 && target<=top,"unknown floor");
            stops.add(target);
        }
        public synchronized Car tick() {
            if (open) open=false;
            else if (!stops.isEmpty()) {
                int target=stops.iterator().next();
                floor+=Integer.compare(target,floor);
                if (floor==target) {
                    stops.remove(target);
                    open=true;
                }
            }
            return new Car(floor,open);
        }
    }

    record Slot(long price, int stock) {
        Slot { positive(price); require(stock>=0,"negative stock"); }
    }
    static class Vending {
        final Map<String,Slot> slots;
        long credit;
        Vending(Map<String,Slot> catalog) { slots=new HashMap<>(Map.copyOf(catalog)); }
        public synchronized void insert(long amount) {
            positive(amount);
            credit=Math.addExact(credit,amount);
        }
        public synchronized long cancel() {
            long refund=credit;
            credit=0;
            return refund;
        }
        public synchronized long buy(String sku) {
            var s=slots.get(id(sku));
            require(s!=null && s.stock()>0,"unavailable");
            require(credit>=s.price(),"insufficient credit");
            slots.put(sku,new Slot(s.price(),s.stock()-1));
            credit-=s.price();
            return cancel();
        }
    }

    interface Auth { boolean accepts(String account, String token); }
    static class ATM {
        final Auth auth;
        final Map<String,Long> ledger;
        long cash;
        ATM(Auth auth, Map<String,Long> opening, long cash) {
            this.auth=Objects.requireNonNull(auth);
            ledger=new HashMap<>(Map.copyOf(opening));
            require(cash>=0 && cash%100==0 && ledger.values().stream().allMatch(n->n>=0),"opening values");
            this.cash=cash;
        }
        public synchronized long balance(String account, String token) {
            require(auth.accepts(id(account),id(token)) && ledger.containsKey(account),"access denied");
            return ledger.get(account);
        }
        public synchronized long withdraw(String account, String token, long amount) {
            long b=balance(account,token);
            positive(amount);
            require(amount%100==0 && amount<=cash && amount<=b,"cannot dispense");
            cash-=amount;
            ledger.put(account,b-amount);
            return b-amount;
        }
    }

    record Loan(String reader, LocalDate due) {}
    static class Library {
        final Set<String> copies;
        final Map<String,Loan> loans=new HashMap<>();
        Library(Set<String> copies) { this.copies=Set.copyOf(copies); }
        public synchronized Loan borrow(String copy, String reader, LocalDate today) {
            require(copies.contains(id(copy)) && !loans.containsKey(copy),"unavailable");
            var loan=new Loan(id(reader),today.plusDays(14));
            loans.put(copy,loan);
            return loan;
        }
        public synchronized long giveBack(String copy, String reader, LocalDate today) {
            var loan=loans.get(copy);
            require(loan!=null && loan.reader().equals(reader) &&
                !today.isBefore(loan.due().minusDays(14)),"invalid return");
            loans.remove(copy);
            return Math.max(0,today.toEpochDay()-loan.due().toEpochDay());
        }
    }

    record Stay(String guest, LocalDate end) {}
    static class Hotel {
        final Map<String,TreeMap<LocalDate,Stay>> rooms=new HashMap<>();
        Hotel(Set<String> names) { for (String room:names) rooms.put(id(room),new TreeMap<>()); }
        public synchronized void book(String room, String guest, LocalDate start, LocalDate end) {
            var cal=rooms.get(room);
            require(cal!=null && start.isBefore(end),"invalid stay");
            var prior=cal.lowerEntry(end);
            require(prior==null || !prior.getValue().end().isAfter(start),"overlap");
            cal.put(start,new Stay(id(guest),end));
        }
        public synchronized void cancel(String room, String guest, LocalDate start) {
            var cal=rooms.get(room);
            require(cal!=null && cal.containsKey(start) && cal.get(start).guest().equals(guest),"invalid booking");
            cal.remove(start);
        }
    }

    record Hold(String buyer, Set<String> seats, long deadline) {}
    static class Cinema {
        final Set<String> seats;
        final Set<String> sold=new HashSet<>();
        final Map<UUID,Hold> holds=new HashMap<>();
        final LongSupplier clock;
        Cinema(Set<String> seats, LongSupplier clock) {
            this.seats=Set.copyOf(seats); this.clock=clock;
        }
        public synchronized UUID hold(String buyer, Set<String> wanted) {
            long now=clock.getAsLong();
            holds.values().removeIf(h->h.deadline()<=now);
            var target=Set.copyOf(wanted);
            require(!target.isEmpty() && seats.containsAll(target) && Collections.disjoint(target,sold)
                && holds.values().stream().allMatch(h->Collections.disjoint(target,h.seats())),"unavailable");
            var key=UUID.randomUUID();
            holds.put(key,new Hold(id(buyer),target,Math.addExact(now,300)));
            return key;
        }
        public synchronized Set<String> confirm(UUID key, String buyer) {
            var h=holds.get(key);
            require(h!=null && h.buyer().equals(buyer) && clock.getAsLong()<h.deadline(),"invalid hold");
            sold.addAll(h.seats());
            holds.remove(key);
            return h.seats();
        }
    }

    record Order(Map<String,Integer> items, long total) {}
    static class Cart {
        final Map<String,Long> prices;
        final Map<String,Integer> items=new HashMap<>();
        Cart(Map<String,Long> prices) {
            this.prices=Map.copyOf(prices);
            prices.values().forEach(Designs::positive);
        }
        public synchronized void set(String sku, int qty) {
            require(prices.containsKey(id(sku)) && qty>=0,"invalid line");
            if (qty==0) items.remove(sku);
            else items.put(sku,qty);
        }
        public synchronized long total() {
            long sum=0;
            for (var e:items.entrySet())
                sum=Math.addExact(sum,Math.multiplyExact(prices.get(e.getKey()),(long)e.getValue()));
            return sum;
        }
        public synchronized Order checkout() {
            require(!items.isEmpty(),"empty cart");
            var order=new Order(Map.copyOf(items),total());
            items.clear();
            return order;
        }
    }

    enum Outcome { APPROVED, DECLINED, UNKNOWN }
    interface Processor { Outcome charge(String key, long amount); }
    record Attempt(long amount, Outcome result) {}
    static class Gateway {
        final Processor processor;
        final Map<String,Attempt> history=new HashMap<>();
        Gateway(Processor p) { processor=Objects.requireNonNull(p); }
        public synchronized Outcome pay(String key, long amount) {
            positive(amount);
            var old=history.get(id(key));
            if (old!=null) {
                require(old.amount()==amount,"key conflict");
                return old.result();
            }
            history.put(key,new Attempt(amount,Outcome.UNKNOWN));
            try {
                var result=Objects.requireNonNull(processor.charge(key,amount));
                history.put(key,new Attempt(amount,result));
                return result;
            } catch (RuntimeException failure) { return Outcome.UNKNOWN; }
        }
    }

    interface Channel { void send(String recipient, String body); }
    static class Notifications {
        final Map<String,Channel> channels;
        Notifications(Map<String,Channel> channels) { this.channels=Map.copyOf(channels); }
        public Map<String,Boolean> deliver(String recipient, String body) {
            id(recipient); id(body);
            Map<String,Boolean> report=new TreeMap<>();
            channels.forEach((name,channel)->{
                try { channel.send(recipient,body); report.put(name,true); }
                catch (RuntimeException failure) { report.put(name,false); }
            });
            return Map.copyOf(report);
        }
    }

    enum Level { DEBUG, INFO, WARN, ERROR }
    record Event(Level level, String message) {}
    interface Sink { void write(Event event); }
    static class Logger {
        final Level threshold;
        final List<Sink> sinks;
        Logger(Level level, List<Sink> sinks) {
            threshold=Objects.requireNonNull(level); this.sinks=List.copyOf(sinks);
        }
        public synchronized int log(Level level, String message) {
            if (level.compareTo(threshold)<0) return 0;
            var event=new Event(level,id(message));
            int errors=0;
            for (var sink:sinks) {
                try { sink.write(event); }
                catch (RuntimeException failure) { errors++; }
            }
            return errors;
        }
    }

    static class Limiter {
        final int limit;
        final long window;
        final LongSupplier clock;
        final Map<String,Deque<Long>> hits=new HashMap<>();
        Limiter(int limit, long seconds, LongSupplier clock) {
            positive(limit); positive(seconds);
            this.limit=limit; window=seconds; this.clock=clock;
        }
        public synchronized boolean allow(String key) {
            long now=clock.getAsLong();
            require(now>=0,"negative clock");
            var q=hits.computeIfAbsent(id(key),k->new ArrayDeque<>());
            while (!q.isEmpty() && q.peekFirst()<=now-window) q.removeFirst();
            if (q.size()>=limit) return false;
            q.addLast(now);
            return true;
        }
    }
    static int checks;
    static void check(boolean condition) {
        if (!condition) throw new AssertionError("check "+(checks+1));
        checks++;
    }
    static void rejects(Runnable call) {
        try { call.run(); }
        catch (IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("expected rejection");
    }
    static int race(BooleanSupplier action) throws Exception {
        var start=new CountDownLatch(1);
        var pool=Executors.newFixedThreadPool(8);
        try {
            var results=new ArrayList<Future<Boolean>>();
            for (int i=0;i<32;i++) results.add(pool.submit(()->{
                start.await();
                try { return action.getAsBoolean(); }
                catch (IllegalArgumentException conflict) { return false; }
            }));
            start.countDown();
            int successes=0;
            for (var f:results) if (f.get(5,TimeUnit.SECONDS)) successes++;
            return successes;
        } finally { pool.shutdownNow(); }
    }
    static void testParking() throws Exception {
        var p=new Parking(1,50);
        check(p.enter("A",0).bay()==0);
        rejects(()->p.enter("B",10));
        check(p.exit("A",61)==100);
        check(race(()->p.enter(UUID.randomUUID().toString(),70)!=null)==1);
    }
    static void testElevator() {
        var e=new Elevator(5);
        e.request(2); e.request(2); e.request(0);
        check(e.tick().equals(new Car(1,false)));
        check(e.tick().equals(new Car(2,true)));
        check(e.tick().equals(new Car(2,false)));
        check(e.tick().floor()==1);
        rejects(()->e.request(6));
    }
    static void testVending() {
        var v=new Vending(Map.of("tea",new Slot(20,1)));
        v.insert(10);
        rejects(()->v.buy("tea"));
        v.insert(15);
        check(v.buy("tea")==5);
        v.insert(20);
        rejects(()->v.buy("tea"));
        check(v.cancel()==20);
    }
    static void testATM() throws Exception {
        var a=new ATM((u,t)->t.equals("ok"),Map.of("a",300L),200);
        rejects(()->a.withdraw("a","bad",100));
        rejects(()->a.withdraw("a","ok",50));
        check(race(()->a.withdraw("a","ok",100)>=0)==2);
        check(a.balance("a","ok")==100);
    }
    static void testLibrary() {
        var l=new Library(Set.of("copy"));
        var d=LocalDate.of(2026,1,1);
        check(l.borrow("copy","a",d).due().equals(d.plusDays(14)));
        rejects(()->l.borrow("copy","b",d));
        rejects(()->l.giveBack("copy","b",d));
        check(l.giveBack("copy","a",d.plusDays(16))==2);
    }
    static void testHotel() throws Exception {
        var h=new Hotel(Set.of("101"));
        var d=LocalDate.of(2026,1,1);
        h.book("101","A",d,d.plusDays(2));
        h.book("101","B",d.plusDays(2),d.plusDays(3));
        rejects(()->h.book("101","C",d.minusDays(1),d.plusDays(4)));
        rejects(()->h.cancel("101","B",d));
        h.cancel("101","A",d);
        check(race(()->{ h.book("101","C",d,d.plusDays(2)); return true; })==1);
    }
    static void testCinema() throws Exception {
        long[] time={0};
        var c=new Cinema(Set.of("A","B"),()->time[0]);
        var key=c.hold("p",Set.of("A"));
        rejects(()->c.hold("q",Set.of("A","B")));
        time[0]=300;
        rejects(()->c.confirm(key,"p"));
        var next=c.hold("q",Set.of("A"));
        rejects(()->c.confirm(next,"p"));
        check(c.confirm(next,"q").contains("A"));
        rejects(()->c.hold("p",Set.of("A")));
        check(race(()->c.hold("p",Set.of("B"))!=null)==1);
    }
    static void testCart() {
        var c=new Cart(Map.of("tea",15L,"max",Long.MAX_VALUE));
        c.set("tea",2);
        check(c.checkout().total()==30 && c.total()==0);
        rejects(c::checkout);
        c.set("max",2);
        try { c.checkout(); throw new AssertionError(); }
        catch (ArithmeticException expected) { checks++; }
        c.set("max",1);
        check(c.total()==Long.MAX_VALUE);
    }
    static void testGateway() throws Exception {
        int[] calls={0};
        var g=new Gateway((k,a)->{ calls[0]++; return Outcome.APPROVED; });
        check(race(()->g.pay("order",500)==Outcome.APPROVED)==32);
        check(calls[0]==1);
        rejects(()->g.pay("order",501));
        var slow=new Gateway((k,a)->{ throw new IllegalStateException(); });
        check(slow.pay("x",5)==Outcome.UNKNOWN);
        check(new Gateway((k,a)->Outcome.DECLINED).pay("x",5)==Outcome.DECLINED);
    }
    static void testNotifications() {
        var received=new ArrayList<String>();
        var n=new Notifications(Map.of("mail",(r,b)->received.add(r+b),
            "sms",(r,b)->{throw new IllegalStateException();}));
        check(n.deliver("A","Hi").equals(Map.of("mail",true,"sms",false)));
        check(received.equals(List.of("AHi")));
        rejects(()->n.deliver("","Hi"));
    }
    static void testLogger() {
        var events=new ArrayList<Event>();
        var l=new Logger(Level.INFO,List.of(e->{throw new IllegalStateException();},events::add));
        check(l.log(Level.DEBUG,"skip")==0 && events.isEmpty());
        check(l.log(Level.INFO,"start")==1);
        check(events.equals(List.of(new Event(Level.INFO,"start"))));
    }
    static void testLimiter() throws Exception {
        long[] time={0};
        var l=new Limiter(2,10,()->time[0]);
        check(race(()->l.allow("A"))==2);
        check(l.allow("B"));
        time[0]=9;
        check(!l.allow("A"));
        time[0]=10;
        check(l.allow("A"));
    }
    public static void main(String[] args) throws Exception {
        testParking(); testElevator(); testVending(); testATM();
        testLibrary(); testHotel(); testCinema(); testCart();
        testGateway(); testNotifications(); testLogger(); testLimiter();
        System.out.println("12 suites passed, "+checks+" checks");
    }
}
