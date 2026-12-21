import java.util.*;
public class Interview200 {
    static class Node {
        int v;
        Node next;
        Node(int v, Node next) { this.v=v; this.next=next; }
        public String toString() {
            List<Integer> r=new ArrayList<>();
            for(Node p=this;p!=null;p=p.next) r.add(p.v);
            return r.toString();
        }
    }
    static Node list(int... a) {
        Node r=null;
        for(int i=a.length-1;i>=0;i--) r=new Node(a[i],r);
        return r;
    }
    record Tree(int x,Tree l,Tree r) {}
    static Tree tree() {
        return new Tree(4,new Tree(2,new Tree(1,null,null),new Tree(3,null,null)),
                        new Tree(7,null,new Tree(9,null,null)));
    }

    // 1 · Maximum subarray — Return the largest nonempty contiguous sum.
    public static Object p001(int[] a){
        int h=0,r=a[0];
        for(int x:a){
            h=Math.max(x,h+x);
            r=Math.max(r,h);
        }
        return r;
    }

    // 2 · Circular maximum — Maximize a nonempty sum on a ring using each position at most once.
    public static Object p002(int[] a){
        int h=0,l=0,m=a[0],w=m,z=0;
        for(int x:a){
            z+=x;
            h=Math.max(x,h+x);
            l=Math.min(x,l+x);
            m=Math.max(m,h);
            w=Math.min(w,l);
        }
        return m<0?m:Math.max(m,z-w);
    }

    // 3 · One trade — Maximize later sale minus earlier purchase. You may skip trading.
    public static Object p003(int[] a){
        int m=a[0],r=0;
        for(int x:a){
            r=Math.max(r,x-m);
            m=Math.min(m,x);
        }
        return r;
    }

    // 4 · Unlimited trades — Maximize profit with one unit held at most, starting and ending flat. No fees.
    public static Object p004(int[] a){
        int r=0;
        for(int i=1;i<a.length;i++){
            r+=Math.max(0,a[i]-a[i-1]);
        }
        return r;
    }

    // 5 · Increasing run — Find the longest strictly increasing contiguous length.
    public static Object p005(int[] a){
        int h=0,r=0,last=a[0];
        for(int x:a){
            h=x>last?h+1:1;
            last=x;
            r=Math.max(r,h);
        }
        return r;
    }

    // 6 · Alternating signs — Find the longest contiguous run alternating strictly positive and negative values. Zero breaks a run.
    public static Object p006(int[] a){
        int h=0,r=0,y=0;
        for(int x:a){
            h=x==0?0:x*y<0?h+1:1;
            y=x;
            r=Math.max(r,h);
        }
        return r;
    }

    // 7 · Equilibrium index — Return the first zero-based position whose left and right sums match, excluding itself. Use -1 if absent.
    public static Object p007(int[] a){
        int l=0,r=Arrays.stream(a).sum();
        for(int i=0;i<a.length;i++){
            r-=a[i];
            if(l==r)return i;
            l+=a[i];
        }
        return -1;
    }

    // 8 · Starting credit — Find the smallest nonnegative initial balance that keeps every cumulative balance nonnegative.
    public static Object p008(int[] a){
        int h=0,r=0;
        for(int x:a){
            h+=x;
            r=Math.max(r,-h);
        }
        return r;
    }

    // 9 · Strict majority — Return 1 if some value occurs strictly more than half the time, otherwise 0.
    public static Object p009(int[] a){
        int c=0,h=0;
        for(int x:a){
            if(h==0)c=x;
            h+=x==c?1:-1;
        }
        h=0;
        for(int x:a)if(x==c)h++;
        return h>a.length/2?1:0;
    }

    // 10 · Second distinct maximum — Return the second largest distinct value or null.
    public static Object p010(int[] a){
        int m=Integer.MIN_VALUE,r=m;
        for(int x:a){
            if(x>m){
                r=m;
                m=x;
            }
            else if(x<m)r=Math.max(r,x);
        }
        return r==Integer.MIN_VALUE?null:r;
    }

    // 11 · Two sum — Return the first pair of distinct indices adding to 3 by earliest end then earliest start, or null.
    public static Object p011(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        for(int i=0;i<a.length;i++){
            int k=3-a[i];
            if(m.containsKey(k))return List.of(m.get(k),i);
            m.putIfAbsent(a[i],i);
        }
        return null;
    }

    // 12 · Pair multiplicity — Count index pairs i < j with sum 3.
    public static Object p012(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        long r=0;
        for(int x:a){
            r+=m.getOrDefault(3-x,0);
            m.merge(x,1,Integer::sum);
        }
        return r;
    }

    // 13 · Closest duplicate — Return the minimum positive distance between equal entries or -1.
    public static Object p013(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        int r=a.length;
        for(int i=0;i<a.length;i++){
            Integer j=m.put(a[i],i);
            if(j!=null)r=Math.min(r,i-j);
        }
        return r==a.length?-1:r;
    }

    // 14 · First unique value — Return the earliest value occurring once or null.
    public static Object p014(int[] a){
        Map<Integer,Integer> m=new LinkedHashMap<>();
        for(int x:a){
            m.merge(x,1,Integer::sum);
        }
        for(int x:m.keySet())if(m.get(x)==1)return x;
        return null;
    }

    // 15 · Longest consecutive set — Find the longest chain of consecutive integer values in arbitrary order. Ignore repeats.
    public static Object p015(int[] a){
        Set<Integer> m=new HashSet<>();
        for(int x:a)m.add(x);
        int r=0;
        for(int x:m)if(!m.contains(x-1)){
            int y=x;
            while(m.contains(y))y++;
            r=Math.max(r,y-x);
        }
        return r;
    }

    // 16 · Exact sum count — Count nonempty subarrays summing to 3.
    public static Object p016(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        m.put(0,1);
        int h=0;
        long r=0;
        for(int x:a){
            h+=x;
            r+=m.getOrDefault(h-3,0);
            m.merge(h,1,Integer::sum);
        }
        return r;
    }

    // 17 · Balanced parity — Count intervals with equal numbers of odd and even items.
    public static Object p017(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        m.put(0,1);
        int h=0;
        long r=0;
        for(int x:a){
            h+=(x%2==0?1:-1);
            r+=m.getOrDefault(h-0,0);
            m.merge(h,1,Integer::sum);
        }
        return r;
    }

    // 18 · Zero sum count — Count nonempty zero-sum intervals.
    public static Object p018(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        m.put(0,1);
        int h=0;
        long r=0;
        for(int x:a){
            h+=x;
            r+=m.getOrDefault(h-0,0);
            m.merge(h,1,Integer::sum);
        }
        return r;
    }

    // 19 · Divisible sums — Count nonempty intervals whose sum is divisible by 3.
    public static Object p019(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        m.put(0,1);
        int h=0;
        long r=0;
        for(int x:a){
            h+=x;
            h=Math.floorMod(h,3);
            r+=m.getOrDefault(h-0,0);
            m.merge(h,1,Integer::sum);
        }
        return r;
    }

    // 20 · Longest zero sum — Return the maximum length of a zero-sum subarray, or 0.
    public static Object p020(int[] a){
        Map<Integer,Integer> m=new HashMap<>();
        m.put(0,-1);
        int h=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            m.putIfAbsent(h,i);
            r=Math.max(r,i-m.get(h));
        }
        return r;
    }

    // 21 · Budget · longest — Find the longest window length with sum ≤ k.
    public static Object p021(int[] a, int k){
        int h=0;
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            while(h>k){
                h-=a[l++];
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 22 · Budget · count — Count all nonempty windows with sum ≤ k.
    public static Object p022(int[] a, int k){
        int h=0;
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            while(h>k){
                h-=a[l++];
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 23 · Distinct labels · longest — Find the longest window length with at most k distinct values.
    public static Object p023(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.size()>k){
                int x=a[l++];
                if(m.merge(x,-1,Integer::sum)==0)m.remove(x);
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 24 · Distinct labels · count — Count all nonempty windows with at most k distinct values.
    public static Object p024(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.size()>k){
                int x=a[l++];
                if(m.merge(x,-1,Integer::sum)==0)m.remove(x);
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 25 · Odd allowance · longest — Find the longest window length with at most k odd entries.
    public static Object p025(int[] a, int k){
        int h=0;
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i]%2;
            while(h>k){
                h-=a[l++]%2;
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 26 · Odd allowance · count — Count all nonempty windows with at most k odd entries.
    public static Object p026(int[] a, int k){
        int h=0;
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i]%2;
            while(h>k){
                h-=a[l++]%2;
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 27 · No repeats · longest — Find the longest window length with no repeated entries (ignore k).
    public static Object p027(int[] a, int k){
        Set<Integer> m=new HashSet<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            while(!m.add(a[i])){
                m.remove(a[l++]);
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 28 · No repeats · count — Count all nonempty windows with no repeated entries (ignore k).
    public static Object p028(int[] a, int k){
        Set<Integer> m=new HashSet<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            while(!m.add(a[i])){
                m.remove(a[l++]);
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 29 · Limited copies · longest — Find the longest window length with each value occurring at most k times.
    public static Object p029(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.get(a[i])>k){
                m.merge(a[l++],-1,Integer::sum);
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 30 · Limited copies · count — Count all nonempty windows with each value occurring at most k times.
    public static Object p030(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.get(a[i])>k){
                m.merge(a[l++],-1,Integer::sum);
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 31 · Value spread · longest — Find the longest window length with maximum minus minimum ≤ k.
    public static Object p031(int[] a, int k){
        TreeMap<Integer,Integer> m=new TreeMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.lastKey()-m.firstKey()>k){
                int x=a[l++];
                if(m.merge(x,-1,Integer::sum)==0)m.remove(x);
            }
            r=Math.max(r,i-l+1);
        }
        return r;
    }

    // 32 · Value spread · count — Count all nonempty windows with maximum minus minimum ≤ k.
    public static Object p032(int[] a, int k){
        TreeMap<Integer,Integer> m=new TreeMap<>();
        int l=0,r=0;
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            while(m.lastKey()-m.firstKey()>k){
                int x=a[l++];
                if(m.merge(x,-1,Integer::sum)==0)m.remove(x);
            }
            r=r+i-l+1;
        }
        return r;
    }

    // 33 · Peak rolling total — Among windows of exactly k items return the largest sum.
    public static Object p033(int[] a, int k){
        int h=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            if(i>=k)h-=a[i-k];
            if(i>=k-1)r=Math.max(r,h);
        }
        return r;
    }

    // 34 · Quietest period — Among windows of exactly k items return the smallest sum.
    public static Object p034(int[] a, int k){
        int h=0,r=Integer.MAX_VALUE;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            if(i>=k)h-=a[i-k];
            if(i>=k-1)r=Math.min(r,h);
        }
        return r;
    }

    // 35 · Most odd events — Among windows of exactly k items return the largest number of odd entries.
    public static Object p035(int[] a, int k){
        int h=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=a[i]%2;
            if(i>=k)h-=a[i-k]%2;
            if(i>=k-1)r=Math.max(r,h);
        }
        return r;
    }

    // 36 · Threshold breaches — Among windows of exactly k items return the largest number of values exceeding k.
    public static Object p036(int[] a, int k){
        int h=0,r=0;
        for(int i=0;i<a.length;i++){
            h+=(a[i]>k?1:0);
            if(i>=k)h-=(a[i-k]>k?1:0);
            if(i>=k-1)r=Math.max(r,h);
        }
        return r;
    }

    // 37 · Shortest funded interval — Return the minimum length whose sum reaches k, or 0.
    public static Object p037(int[] a, int k){
        int l=0,h=0,r=a.length+1;
        for(int i=0;i<a.length;i++){
            h+=a[i];
            while(h>=k){
                r=Math.min(r,i-l+1);
                h-=a[l++];
            }
        }
        return r>a.length?0:r;
    }

    // 38 · Rolling cardinality — Return distinct counts for every width-k window in start order.
    public static Object p038(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        List<Integer> r=new ArrayList<>();
        for(int i=0;i<a.length;i++){
            m.merge(a[i],1,Integer::sum);
            if(i>=k&&m.merge(a[i-k],-1,Integer::sum)==0)m.remove(a[i-k]);
            if(i>=k-1)r.add(m.size());
        }
        return r;
    }

    // 39 · Rolling maximum — Return each width-k window’s maximum in order.
    public static Object p039(int[] a, int k){
        Deque<Integer> q=new ArrayDeque<>();
        List<Integer> r=new ArrayList<>();
        for(int i=0;i<a.length;i++){
            if(!q.isEmpty()&&q.peek()<=i-k)q.remove();
            while(!q.isEmpty()&&a[q.peekLast()]<=a[i])q.removeLast();
            q.add(i);
            if(i>=k-1)r.add(a[q.peek()]);
        }
        return r;
    }

    // 40 · Rolling minimum — Return each width-k window’s minimum in order.
    public static Object p040(int[] a, int k){
        Deque<Integer> q=new ArrayDeque<>();
        List<Integer> r=new ArrayList<>();
        for(int i=0;i<a.length;i++){
            if(!q.isEmpty()&&q.peek()<=i-k)q.remove();
            while(!q.isEmpty()&&a[q.peekLast()]>=a[i])q.removeLast();
            q.add(i);
            if(i>=k-1)r.add(a[q.peek()]);
        }
        return r;
    }

    // 41 · First occurrence — Return the first index equal to k. Use -1 for a missing position or undefined value.
    public static Object p041(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return l<a.length&&a[l]==k?l:-1;
    }

    // 42 · Last occurrence — Return the last index equal to k. Use -1 for a missing position or undefined value.
    public static Object p042(int[] a, int k){
        int u=0,zu=a.length;
        while(u<zu){
            int m=(u+zu)>>>1;
            if(a[m]<=k)u=m+1;
            else zu=m;
        }
        return u>0&&a[u-1]==k?u-1:-1;
    }

    // 43 · Strict predecessor — Return the index of the last value below k. Use -1 for a missing position or undefined value.
    public static Object p043(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return l-1;
    }

    // 44 · Strict successor — Return the index of the first value above k. Use -1 for a missing position or undefined value.
    public static Object p044(int[] a, int k){
        int u=0,zu=a.length;
        while(u<zu){
            int m=(u+zu)>>>1;
            if(a[m]<=k)u=m+1;
            else zu=m;
        }
        return u<a.length?u:-1;
    }

    // 45 · Rank query — Return the number of values strictly below k. Use -1 for a missing position or undefined value.
    public static Object p045(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return l;
    }

    // 46 · Multiplicity — Return the number of copies of k. Use -1 for a missing position or undefined value.
    public static Object p046(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        int u=0,zu=a.length;
        while(u<zu){
            int m=(u+zu)>>>1;
            if(a[m]<=k)u=m+1;
            else zu=m;
        }
        return u-l;
    }

    // 47 · Inclusive range — Return the number of entries in [k, k+2]. Use -1 for a missing position or undefined value.
    public static Object p047(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        int u=0,zu=a.length;
        while(u<zu){
            int m=(u+zu)>>>1;
            if(a[m]<=k+2)u=m+1;
            else zu=m;
        }
        return u-l;
    }

    // 48 · Closest value — Return the value nearest k, ties favor smaller. Use -1 for a missing position or undefined value.
    public static Object p048(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return a.length==0?-1:l==0?a[0]:l==a.length||k-a[l-1]<=a[l]-k?a[l-1]:a[l];
    }

    // 49 · Distance to target — Return the minimum absolute difference to k. Use -1 for a missing position or undefined value.
    public static Object p049(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return a.length==0?-1:Math.min(l==0?99999:k-a[l-1],l==a.length?99999:a[l]-k);
    }

    // 50 · Sorted majority — Return the 1 if k occurs more than n/2 times, else 0. Use -1 for a missing position or undefined value.
    public static Object p050(int[] a, int k){
        int l=0,zl=a.length;
        while(l<zl){
            int m=(l+zl)>>>1;
            if(a[m]<k)l=m+1;
            else zl=m;
        }
        return l+a.length/2<a.length&&a[l+a.length/2]==k?1:0;
    }

    // 51 · Eating speed — Find minimum units per hour to finish all piles in k hours, one pile per hour at most.
    public static Object p051(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            for(int x:a)c+=(x+m-1)/m;
            if(c<=k)h=m;
            else l=m+1;
        }
        return l;
    }

    // 52 · Bag splitting — Minimize largest bag size after at most k binary splits into positive integer bags.
    public static Object p052(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            for(int x:a)c+=(x-1)/m;
            if(c<=k)h=m;
            else l=m+1;
        }
        return l;
    }

    // 53 · Ribbon cutting — Maximize equal piece length for at least k pieces cut without joining. Return 0 if impossible.
    public static Object p053(int[] a, int k){
        int l=0,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h+1)/2;
            int c=0;
            for(int x:a)c+=x/m;
            if(c>=k)l=m;
            else h=m-1;
        }
        return l;
    }

    // 54 · Saw height — Find the highest integer saw setting collecting at least k units above the cut.
    public static Object p054(int[] a, int k){
        int l=0,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h+1)/2;
            int c=0;
            for(int x:a)c+=Math.max(0,x-m);
            if(c>=k)l=m;
            else h=m-1;
        }
        return l;
    }

    // 55 · Parallel batteries — Maximize integer runtime for n machines using these n batteries plus k extra unit batteries, with instantaneous swaps.
    public static Object p055(int[] a, int k){
        int l=0,h=Arrays.stream(a).sum()+k;
        while(l<h){
            int m=(l+h+1)/2;
            int c=0;
            for(int x:a)c+=Math.min(x,m);
            c+=k;
            if(c>=(long)a.length*m)l=m;
            else h=m-1;
        }
        return l;
    }

    // 56 · Ship in order — Minimize daily capacity to ship in order in at most k days. Packages cannot split.
    public static Object p056(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            c=1;
            int load=0;
            for(int x:a){
                if(x>m){
                    c=k+1;
                    break;
                }
                if(load+x>m){
                    c++;
                    load=0;
                }
                load+=x;
            }
            if(c<=k)h=m;
            else l=m+1;
        }
        return l;
    }

    // 57 · Fair division — Maximize the smallest sum among k nonempty consecutive groups.
    public static Object p057(int[] a, int k){
        int l=0,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h+1)/2;
            int c=0;
            int h1=0;
            for(int x:a){
                h1+=x;
                if(h1>=m){
                    c++;
                    h1=0;
                }
            }
            if(c>=k)l=m;
            else h=m-1;
        }
        return l;
    }

    // 58 · Selection by rank — Return the kth smallest value counting repetitions.
    public static Object p058(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            for(int x:a)if(x<=m)c++;
            if(c>=k)h=m;
            else l=m+1;
        }
        return l;
    }

    // 59 · Independent picks — Minimize the maximum picked value when selecting ceil(k/2) nonadjacent positions.
    public static Object p059(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            for(int i=0;i<a.length;i++)if(a[i]<=m){
                c++;
                i++;
            }
            if(c>=(k+1)/2)h=m;
            else l=m+1;
        }
        return l;
    }

    // 60 · Bloom deadline — Find the earliest day with k consecutive flowers open. Each entry is its opening day.
    public static Object p060(int[] a, int k){
        int l=1,h=Arrays.stream(a).sum();
        while(l<h){
            int m=(l+h)/2;
            int c=0;
            int w=0;
            for(int x:a){
                w=x<=m?w+1:0;
                c=Math.max(c,w);
            }
            if(c>=k)h=m;
            else l=m+1;
        }
        return l;
    }

    // 61 · Next greater index — For every position return the index of the nearest later value > the current one. Missing gives -1.
    public static Object p061(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=a.length-1;i>=0;i--){
            while(!q.isEmpty()&&!(a[q.peek()]>a[i]))q.pop();
            r[i]=q.isEmpty()?-1:q.peek();
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 62 · Previous smaller index — For every position return the index of the nearest earlier value < the current one. Missing gives -1.
    public static Object p062(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=0;i<a.length;i++){
            while(!q.isEmpty()&&!(a[q.peek()]<a[i]))q.pop();
            r[i]=q.isEmpty()?-1:q.peek();
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 63 · Warmer days — For every position return the distance to the nearest later value > the current one. Missing gives 0.
    public static Object p063(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=a.length-1;i>=0;i--){
            while(!q.isEmpty()&&!(a[q.peek()]>a[i]))q.pop();
            r[i]=q.isEmpty()?0:q.peek()-i;
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 64 · Stock span — Return consecutive days ending today with prices ≤ today’s, for each day.
    public static Object p064(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=0;i<a.length;i++){
            while(!q.isEmpty()&&!(a[q.peek()]>a[i]))q.pop();
            r[i]=i-(q.isEmpty()?-1:q.peek());
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 65 · First discount index — For every position return the index of the nearest later value <= the current one. Missing gives -1.
    public static Object p065(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=a.length-1;i>=0;i--){
            while(!q.isEmpty()&&!(a[q.peek()]<=a[i]))q.pop();
            r[i]=q.isEmpty()?-1:q.peek();
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 66 · Previous blocking tower — For every position return the index of the nearest earlier value >= the current one. Missing gives -1.
    public static Object p066(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        int[] r=new int[a.length];
        for(int i=0;i<a.length;i++){
            while(!q.isEmpty()&&!(a[q.peek()]>=a[i]))q.pop();
            r[i]=q.isEmpty()?-1:q.peek();
            q.push(i);
        }
        return Arrays.toString(r);
    }

    // 67 · Histogram — Return the largest rectangle area under unit-width bars.
    public static Object p067(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        long r=0;
        for(int i=0;i<=a.length;i++){
            while(!q.isEmpty()&&(i==a.length||a[q.peek()]>=a[i])){
                int j=q.pop(),l=q.isEmpty()?-1:q.peek();
                r=Math.max(r,(long)a[j]*(i-l-1));
            }
            q.push(i);
        }
        return r;
    }

    // 68 · Sum of minima — Return the sum of the minima of all nonempty subarrays.
    public static Object p068(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        long r=0;
        for(int i=0;i<=a.length;i++){
            while(!q.isEmpty()&&(i==a.length||a[q.peek()]>=a[i])){
                int j=q.pop(),l=q.isEmpty()?-1:q.peek();
                r=r+(long)a[j]*(j-l)*(i-j);
            }
            q.push(i);
        }
        return r;
    }

    // 69 · Sum of maxima — Return the sum of the maxima of all nonempty subarrays.
    public static Object p069(int[] a){
        Deque<Integer> q=new ArrayDeque<>();
        long r=0;
        for(int i=0;i<=a.length;i++){
            while(!q.isEmpty()&&(i==a.length||a[q.peek()]<=a[i])){
                int j=q.pop(),l=q.isEmpty()?-1:q.peek();
                r=r+(long)a[j]*(j-l)*(i-j);
            }
            q.push(i);
        }
        return r;
    }

    // 70 · Rainwater — Return trapped volume between unit-width bars.
    public static Object p070(int[] a){
        int l=0,h=a.length-1,x=0,y=0,r=0;
        while(l<=h){
            if(a[l]<=a[h]){
                x=Math.max(x,a[l]);
                r+=x-a[l++];
            }
            else{
                y=Math.max(y,a[h]);
                r+=y-a[h--];
            }
        }
        return r;
    }

    // 71 · Population count — Return the number of set bits.
    public static Object p071(int x){
        int r=0;
        while(x!=0){
            x&=x-1;
            r++;
        }
        return r;
    }

    // 72 · Power of two — Return the boolean indicating an exact power of two.
    public static Object p072(int x){
        int y=x&(x-1);
        return x>0&&y==0;
    }

    // 73 · Isolate low bit — Return the value of the least significant set bit, or 0.
    public static Object p073(int x){
        int y=-x;
        return x&y;
    }

    // 74 · Highest power — Return the largest power of two ≤ x or 0.
    public static Object p074(int x){
        int r=x==0?0:1;
        while(r>0&&r<=x/2){
            r*=2;
        }
        return r;
    }

    // 75 · Gray encoder — Return the reflected Gray code integer for x.
    public static Object p075(int x){
        int y=x>>>1;
        return x^y;
    }

    // 76 · Gray decoder — Return the binary integer represented by Gray code x.
    public static Object p076(int x){
        int r=0;
        while(x>0){
            r^=x;
            x>>>=1;
        }
        return r;
    }

    // 77 · Binary gap — Return the maximum distance between consecutive set bits or 0.
    public static Object p077(int x){
        int j=-1,r=0;
        for(int i=0;x>0;i++,x>>>=1){
            if((x&1)==1){
                if(j>=0)r=Math.max(r,i-j);
                j=i;
            }
        }
        return r;
    }

    // 78 · Longest ones — Return the length of the longest contiguous run of one bits.
    public static Object p078(int x){
        int r=0;
        while(x!=0){
            x&=x>>>1;
            r++;
        }
        return r;
    }

    // 79 · Reverse word — Return the unsigned decimal value after reversing 32 bits.
    public static Object p079(int x){
        long r=0;
        for(int i=0;i<32;i++){
            r=2*r+(x&1);
            x>>>=1;
        }
        return r;
    }

    // 80 · Next all-ones mask — Return the smallest nonnegative all-ones mask ≥ x, allowing 0.
    public static Object p080(int x){
        for(int i=1;i<32;i*=2){
            x|=x>>>i;
        }
        return x;
    }

    // 81 · Reverse links — Return the reversed list.
    public static Object p081(Node a){
        Node r=null;
        while(a!=null){
            Node b=a.next;
            a.next=r;
            r=a;
            a=b;
        }
        return r;
    }

    // 82 · Upper middle — Return the later middle value for even length, or null if empty.
    public static Object p082(Node a){
        Node b=a;
        while(b!=null&&b.next!=null){
            b=b.next.next;
            a=a.next;
        }
        return a==null?null:a.v;
    }

    // 83 · Collapse runs — Keep one node per distinct value in sorted order.
    public static Object p083(Node a){
        Node b=a;
        while(b!=null&&b.next!=null){
            if(b.v==b.next.v)b.next=b.next.next;
            else b=b.next;
        }
        return a;
    }

    // 84 · Remove duplicated keys — Retain only values occurring exactly once.
    public static Object p084(Node a){
        Node d=new Node(0,a),b=d;
        while(a!=null){
            Node z=a;
            while(z.next!=null&&z.next.v==a.v)z=z.next;
            if(z==a)b=a;
            else b.next=z.next;
            a=z.next;
        }
        return d.next;
    }

    // 85 · Swap pairs — Swap adjacent nodes in pairs. Keep an odd tail.
    public static Object p085(Node a){
        Node d=new Node(0,a),b=d;
        while(b.next!=null&&b.next.next!=null){
            Node x=b.next,y=x.next;
            x.next=y.next;
            y.next=x;
            b.next=y;
            b=x;
        }
        return d.next;
    }

    // 86 · Odd positions first — Group one-based odd positions before even positions, preserving order within each group.
    public static Object p086(Node a){
        if(a==null)return null;
        Node o=a,e=a.next,b=e;
        while(e!=null&&e.next!=null){
            o.next=e.next;
            o=o.next;
            e.next=o.next;
            e=e.next;
        }
        o.next=b;
        return a;
    }

    // 87 · Delete second from end — Remove the penultimate node. Leave lists shorter than two unchanged.
    public static Object p087(Node a){
        if(a==null||a.next==null)return a;
        Node d=new Node(0,a),b=d,c=a.next;
        while(c.next!=null){
            c=c.next;
            b=b.next;
        }
        b.next=b.next.next;
        return d.next;
    }

    // 88 · Rotate last to front — Move the last node to the head.
    public static Object p088(Node a){
        if(a==null||a.next==null)return a;
        Node b=a;
        while(b.next.next!=null){
            b=b.next;
        }
        Node c=b.next;
        b.next=null;
        c.next=a;
        return c;
    }

    // 89 · Sorted insertion — Insert a new node with value 2 after all existing equals.
    public static Object p089(Node a){
        Node d=new Node(0,a),b=d;
        while(b.next!=null&&b.next.v<=2){
            b=b.next;
        }
        b.next=new Node(2,b.next);
        return d.next;
    }

    // 90 · Split by parity — Move even values before odd values, stably.
    public static Object p090(Node a){
        Node d=new Node(0,null),e=d,h=new Node(0,null),o=h;
        while(a!=null){
            if(a.v%2==0){
                e.next=a;
                e=a;
            }
            else{
                o.next=a;
                o=a;
            }
            a=a.next;
        }
        o.next=null;
        e.next=h.next;
        return d.next;
    }

    // 91 · Tree height — Return the number of nodes on the longest root-to-leaf path. Empty gives 0.
    public static Object p091(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=1+Math.max(l,r);
                return z;
            }
        }
        return new F().go(a);
    }

    // 92 · Minimum depth — Return the shortest root-to-leaf length in nodes or 0 if empty.
    public static Object p092(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=1+(l==0||r==0?Math.max(l,r):Math.min(l,r));
                return z;
            }
        }
        return new F().go(a);
    }

    // 93 · Leaf count — Count nodes with no children.
    public static Object p093(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=v.l==null&&v.r==null?1:l+r;
                return z;
            }
        }
        return new F().go(a);
    }

    // 94 · Left leaf total — Sum leaf keys that are left children. The root never qualifies.
    public static Object p094(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=l+r+(v.l!=null&&v.l.l==null&&v.l.r==null?v.l.x:0);
                return z;
            }
        }
        return new F().go(a);
    }

    // 95 · Root to leaf maximum — Return the maximum sum from root to a leaf. Empty gives 0.
    public static Object p095(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=v.x+(v.l==null?r:v.r==null?l:Math.max(l,r));
                return z;
            }
        }
        return new F().go(a);
    }

    // 96 · Height balance — Return height in nodes if every node has child heights differing by at most one. Return -1 on imbalance.
    public static Object p096(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r),z=l<0||r<0||Math.abs(l-r)>1?-1:1+Math.max(l,r);
                return z;
            }
        }
        return new F().go(a);
    }

    // 97 · Full binary test — Return 1 if each node has zero or two children and 0 otherwise. Empty qualifies.
    public static Object p097(Tree a){
        class F{
            int go(Tree v){
                if(v==null)return 1;
                int l=go(v.l),r=go(v.r),z=(v.l==null)==(v.r==null)?l*r:0;
                return z;
            }
        }
        return new F().go(a);
    }

    // 98 · Diameter — Return the longest simple path length in edges. Empty gives 0.
    public static Object p098(Tree a){
        if(a==null)return 0;
        class F{
            int best=0;
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r);
                best=Math.max(best,l+r);
                return 1+Math.max(l,r);
            }
        }
        F f=new F();
        f.go(a);
        return f.best;
    }

    // 99 · Maximum path sum — Return the largest sum of any nonempty simple path. Empty gives 0.
    public static Object p099(Tree a){
        if(a==null)return 0;
        class F{
            int best=Integer.MIN_VALUE;
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r);
                best=Math.max(best,v.x+l+r);
                return Math.max(0,v.x+Math.max(l,r));
            }
        }
        F f=new F();
        f.go(a);
        return f.best;
    }

    // 100 · Tree tilt — Return the sum over nodes of absolute differences between left and right subtree sums. Empty gives 0.
    public static Object p100(Tree a){
        if(a==null)return 0;
        class F{
            int best=0;
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r);
                best=best+Math.abs(l-r);
                return v.x+l+r;
            }
        }
        F f=new F();
        f.go(a);
        return f.best;
    }

    // 101 · Largest subtree total — Return the maximum sum of all keys in a subtree rooted at any node. Empty gives 0.
    public static Object p101(Tree a){
        if(a==null)return 0;
        class F{
            int best=Integer.MIN_VALUE;
            int go(Tree v){
                if(v==null)return 0;
                int l=go(v.l),r=go(v.r);
                best=Math.max(best,v.x+l+r);
                return v.x+l+r;
            }
        }
        F f=new F();
        f.go(a);
        return f.best;
    }

    // 102 · Right view — Return the last key at each depth from left to right. Omit missing nodes.
    public static Object p102(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(last);
        }
        return r;
    }

    // 103 · Left view — Return the first key at each depth from left to right. Omit missing nodes.
    public static Object p103(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(first);
        }
        return r;
    }

    // 104 · Level totals — Return the sum at each depth. Omit missing nodes.
    public static Object p104(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(sum);
        }
        return r;
    }

    // 105 · Row maximum — Return the largest key at each depth. Omit missing nodes.
    public static Object p105(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(max);
        }
        return r;
    }

    // 106 · Level width — Return the number of actual nodes per depth, excluding gaps. Omit missing nodes.
    public static Object p106(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(n);
        }
        return r;
    }

    // 107 · Deepest leaves — Return the sum of keys on the deepest level or 0. Omit missing nodes.
    public static Object p107(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(sum);
        }
        return r.isEmpty()?0:r.get(r.size()-1);
    }

    // 108 · Best level — Return the shallowest zero-based depth with maximum key sum, or -1. Omit missing nodes.
    public static Object p108(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(sum);
        }
        return r.isEmpty()?-1:r.indexOf(Collections.max(r));
    }

    // 109 · Zigzag traversal — Return the flattened level order alternating forward and reversed rows starting forward. Omit missing nodes.
    public static Object p109(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<Integer> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            if(flip)Collections.reverse(row);
            flip=!flip;
            r.addAll(row);
        }
        return r;
    }

    // 110 · Bottom-up traversal — Return the levels from deepest to root, preserving left to right order inside each. Omit missing nodes.
    public static Object p110(Tree a){
        Deque<Tree> q=new ArrayDeque<>();
        if(a!=null)q.add(a);
        List<List<Integer>> r=new ArrayList<>();
        boolean flip=false;
        while(!q.isEmpty()){
            int n=q.size(),first=q.peek().x,last=0,max=first,sum=0;
            List<Integer> row=new ArrayList<>();
            for(int i=0;i<n;i++){
                Tree v=q.remove();
                last=v.x;
                row.add(last);
                sum+=last;
                max=Math.max(max,last);
                if(v.l!=null)q.add(v.l);
                if(v.r!=null)q.add(v.r);
            }
            r.add(row);
        }
        Collections.reverse(r);
        return r;
    }

    // 111 · Palindrome length — Return the longest palindromic substring length or zero.
    public static Object p111(String a){
        int r=0;
        for(int c=0;c<2*a.length()-1;c++){
            int l=c/2,h=(c+1)/2;
            while(l>=0&&h<a.length()&&a.charAt(l)==a.charAt(h)){
                r=Math.max(r,h-l+1);
                l--;
                h++;
            }
        }
        return r;
    }

    // 112 · Palindrome count — Count all palindromic substring occurrences.
    public static Object p112(String a){
        int r=0;
        for(int c=0;c<2*a.length()-1;c++){
            int l=c/2,h=(c+1)/2;
            while(l>=0&&h<a.length()&&a.charAt(l)==a.charAt(h)){
                r=r+1;
                l--;
                h++;
            }
        }
        return r;
    }

    // 113 · Almost palindrome — Can deleting at most one character yield a palindrome?
    public static Object p113(String a){
        class F{
            boolean ok(int l,int h){
                while(l<h)if(a.charAt(l++)!=a.charAt(h--))return false;
                return true;
            }
        }
        int l=0,h=a.length()-1;
        while(l<h){
            if(a.charAt(l)!=a.charAt(h))return new F().ok(l+1,h)||new F().ok(l,h-1);
            l++;
            h--;
        }
        return true;
    }

    // 114 · Palindrome assembly — Return the maximum palindrome length using any subset of letters in any order.
    public static Object p114(String a){
        int[] m=new int[26];
        int r=0;
        for(int i=0;i<a.length();i++){
            char x=a.charAt(i);
            if(++m[x-97]%2==0)r+=2;
        }
        return Math.min(a.length(),r+1);
    }

    // 115 · Adjacent cancellation — Repeatedly remove adjacent equal pairs. Return the stable string.
    public static Object p115(String a){
        StringBuilder r=new StringBuilder();
        for(char x:a.toCharArray()){
            int j=r.length()-1;
            if(j>=0&&r.charAt(j)==x)r.setLength(j);
            else r.append(x);
        }
        return r.toString();
    }

    // 116 · Unique lexicographic subsequence — Return the lexicographically smallest subsequence containing every distinct letter once.
    public static Object p116(String a){
        int[] m=new int[26];
        boolean[] u=new boolean[26];
        for(int i=0;i<a.length();i++)m[a.charAt(i)-97]++;
        StringBuilder r=new StringBuilder();
        for(int i=0;i<a.length();i++){
            char x=a.charAt(i);
            m[x-97]--;
            if(u[x-97])continue;
            while(r.length()>0){
                int j=r.length()-1;
                char y=r.charAt(j);
                if(y<x||m[y-97]==0)break;
                u[y-97]=false;
                r.setLength(j);
            }
            r.append(x);
            u[x-97]=true;
        }
        return r.toString();
    }

    // 117 · Longest border — Return the length of the longest proper prefix that is also a suffix. Empty gives 0.
    public static Object p117(String a){
        int n=a.length(),j=0;
        if(n==0)return 0;
        int[] m=new int[n];
        for(int i=1;i<n;i++){
            while(j>0&&a.charAt(j)!=a.charAt(i))j=m[j-1];
            if(a.charAt(j)==a.charAt(i))j++;
            m[i]=j;
        }
        return j;
    }

    // 118 · Repeated block — Return the shortest block length that tiles the entire string, allowing a single copy. Empty gives 0.
    public static Object p118(String a){
        int n=a.length(),j=0;
        if(n==0)return 0;
        int[] m=new int[n];
        for(int i=1;i<n;i++){
            while(j>0&&a.charAt(j)!=a.charAt(i))j=m[j-1];
            if(a.charAt(j)==a.charAt(i))j++;
            m[i]=j;
        }
        return n%(n-j)==0?n-j:n;
    }

    // 119 · Append to repeat — Return the minimum characters to append to obtain at least two copies of a block. Empty gives 0.
    public static Object p119(String a){
        int n=a.length(),j=0;
        if(n==0)return 0;
        int[] m=new int[n];
        for(int i=1;i<n;i++){
            while(j>0&&a.charAt(j)!=a.charAt(i))j=m[j-1];
            if(a.charAt(j)==a.charAt(i))j++;
            m[i]=j;
        }
        return n%(n-j)==0&&j>0?0:n-j-n%(n-j);
    }

    // 120 · Partition labels — Return lengths of the most pieces possible so each letter appears in only one piece.
    public static Object p120(String a){
        int[] m=new int[26];
        for(int i=0;i<a.length();i++)m[a.charAt(i)-97]=i;
        List<Integer> r=new ArrayList<>();
        int l=0,h=0;
        for(int i=0;i<a.length();i++){
            h=Math.max(h,m[a.charAt(i)-97]);
            if(i==h){
                r.add(i-l+1);
                l=i+1;
            }
        }
        return r;
    }

    // 121 · Common subsequence — Return the longest common subsequence length.
    public static Object p121(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?1+d[i-1][j-1]:Math.max(d[i-1][j],d[i][j-1]);
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 122 · Shortest supersequence — Return the shortest length containing both strings as subsequences.
    public static Object p122(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?1+d[i-1][j-1]:Math.max(d[i-1][j],d[i][j-1]);
                best=Math.max(best,d[i][j]);
            }
        }
        return n+m-d[n][m];
    }

    // 123 · Deletion distance — Return the minimum total deletions from both strings to make them equal.
    public static Object p123(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?1+d[i-1][j-1]:Math.max(d[i-1][j],d[i][j-1]);
                best=Math.max(best,d[i][j]);
            }
        }
        return n+m-2*d[n][m];
    }

    // 124 · Common substring — Find the longest contiguous common length.
    public static Object p124(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?1+d[i-1][j-1]:0;
                best=Math.max(best,d[i][j]);
            }
        }
        return best;
    }

    // 125 · Edit distance — Find minimum unit insertions, deletions and substitutions to turn a into b.
    public static Object p125(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=0;i<=n;i++)d[i][0]=i;
        for(int j=0;j<=m;j++)d[0][j]=j;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?d[i-1][j-1]:1+Math.min(d[i-1][j-1],Math.min(d[i-1][j],d[i][j-1]));
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 126 · Adjacent transposition — Compute optimal string alignment distance with unit edits and adjacent transposition. Each substring may be edited once.
    public static Object p126(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=0;i<=n;i++)d[i][0]=i;
        for(int j=0;j<=m;j++)d[0][j]=j;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=Math.min(i>1&&j>1&&a.charAt(i-2)==b.charAt(j-1)&&a.charAt(i-1)==b.charAt(j-2)?1+d[i-2][j-2]:9999,eq?d[i-1][j-1]:1+Math.min(d[i-1][j-1],Math.min(d[i-1][j],d[i][j-1])));
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 127 · ASCII deletion cost — Minimize total deleted character codes to make both strings equal.
    public static Object p127(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++)d[i][0]=d[i-1][0]+a.charAt(i-1);
        for(int j=1;j<=m;j++)d[0][j]=d[0][j-1]+b.charAt(j-1);
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=eq?d[i-1][j-1]:Math.min(d[i-1][j]+a.charAt(i-1),d[i][j-1]+b.charAt(j-1));
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 128 · Distinct embeddings — Count index selections in a spelling b modulo 1000000007.
    public static Object p128(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=0;i<=n;i++)d[i][0]=1;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=(d[i-1][j]+(eq?d[i-1][j-1]:0))%1000000007;
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 129 · Interleaved matches — Count nonempty pairs of equal subsequences by their two index selections modulo 1000000007.
    public static Object p129(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=(d[i-1][j]+d[i][j-1]+1000000007L+(eq?1:-d[i-1][j-1]))%1000000007;
                best=Math.max(best,d[i][j]);
            }
        }
        return d[n][m];
    }

    // 130 · Local alignment — Maximize alignment score over substrings with match +2, mismatch −1, gap −1. Empty scores 0.
    public static Object p130(String a, String b){
        int n=a.length(),m=b.length();
        long[][] d=new long[n+1][m+1];
        long best=0;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                boolean eq=a.charAt(i-1)==b.charAt(j-1);
                d[i][j]=Math.max(0,Math.max(d[i-1][j-1]+(eq?2:-1),Math.max(d[i-1][j],d[i][j-1])-1));
                best=Math.max(best,d[i][j]);
            }
        }
        return best;
    }

    // 131 · Fewest hops — Return the minimum hops from 0 to V−1, or -1.
    public static Object p131(int[][] a){
        int n=a.length;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        d[0]=0;
        long[] w=new long[n];
        w[0]=1;
        Deque<Integer> q=new ArrayDeque<>();
        q.add(0);
        int count=0,max=0;
        while(!q.isEmpty()){
            int v=q.remove();
            count++;
            max=d[v];
            for(int u:a[v]){
                if(d[u]<0){
                    d[u]=d[v]+1;
                    q.add(u);
                }
                if(d[u]==d[v]+1)w[u]=(w[u]+w[v])%1000000007;
            }
        }
        return d[n-1];
    }

    // 132 · Shortest route count — Return the number of shortest routes from 0 to V−1 modulo 1000000007, counting parallel edges separately.
    public static Object p132(int[][] a){
        int n=a.length;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        d[0]=0;
        long[] w=new long[n];
        w[0]=1;
        Deque<Integer> q=new ArrayDeque<>();
        q.add(0);
        int count=0,max=0;
        while(!q.isEmpty()){
            int v=q.remove();
            count++;
            max=d[v];
            for(int u:a[v]){
                if(d[u]<0){
                    d[u]=d[v]+1;
                    q.add(u);
                }
                if(d[u]==d[v]+1)w[u]=(w[u]+w[v])%1000000007;
            }
        }
        return w[n-1];
    }

    // 133 · Broadcast time — Return the time until every vertex receives a message starting at 0, one hop per tick, or -1 if impossible.
    public static Object p133(int[][] a){
        int n=a.length;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        d[0]=0;
        long[] w=new long[n];
        w[0]=1;
        Deque<Integer> q=new ArrayDeque<>();
        q.add(0);
        int count=0,max=0;
        while(!q.isEmpty()){
            int v=q.remove();
            count++;
            max=d[v];
            for(int u:a[v]){
                if(d[u]<0){
                    d[u]=d[v]+1;
                    q.add(u);
                }
                if(d[u]==d[v]+1)w[u]=(w[u]+w[v])%1000000007;
            }
        }
        return count<n?-1:max;
    }

    // 134 · Unreachable vertices — Return the number of vertices unreachable from 0.
    public static Object p134(int[][] a){
        int n=a.length;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        d[0]=0;
        long[] w=new long[n];
        w[0]=1;
        Deque<Integer> q=new ArrayDeque<>();
        q.add(0);
        int count=0,max=0;
        while(!q.isEmpty()){
            int v=q.remove();
            count++;
            max=d[v];
            for(int u:a[v]){
                if(d[u]<0){
                    d[u]=d[v]+1;
                    q.add(u);
                }
                if(d[u]==d[v]+1)w[u]=(w[u]+w[v])%1000000007;
            }
        }
        return n-count;
    }

    // 135 · Course schedule — Return true if every task can finish given prerequisite edges.
    public static Object p135(int[][] a){
        int n=a.length,c=0,z=0;
        boolean unique=true;
        int[] d=new int[n],h=new int[n];
        long[] w=new long[n];
        w[0]=1;
        for(int[] row:a)for(int u:row)d[u]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++)if(d[i]==0)q.add(i);
        List<Integer> r=new ArrayList<>();
        while(!q.isEmpty()){
            if(q.size()>1)unique=false;
            int v=q.remove();
            r.add(v);
            c++;
            z=Math.max(z,h[v]+1);
            for(int u:a[v]){
                h[u]=Math.max(h[u],h[v]+1);
                w[u]=(w[u]+w[v])%1000000007;
                if(--d[u]==0)q.add(u);
            }
        }
        return c==n;
    }

    // 136 · Build order — Return any valid topological order or [] for a cycle.
    public static Object p136(int[][] a){
        int n=a.length,c=0,z=0;
        boolean unique=true;
        int[] d=new int[n],h=new int[n];
        long[] w=new long[n];
        w[0]=1;
        for(int[] row:a)for(int u:row)d[u]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++)if(d[i]==0)q.add(i);
        List<Integer> r=new ArrayList<>();
        while(!q.isEmpty()){
            if(q.size()>1)unique=false;
            int v=q.remove();
            r.add(v);
            c++;
            z=Math.max(z,h[v]+1);
            for(int u:a[v]){
                h[u]=Math.max(h[u],h[v]+1);
                w[u]=(w[u]+w[v])%1000000007;
                if(--d[u]==0)q.add(u);
            }
        }
        return c==n?r:List.of();
    }

    // 137 · Unique ordering — Return true if there is exactly one topological order.
    public static Object p137(int[][] a){
        int n=a.length,c=0,z=0;
        boolean unique=true;
        int[] d=new int[n],h=new int[n];
        long[] w=new long[n];
        w[0]=1;
        for(int[] row:a)for(int u:row)d[u]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++)if(d[i]==0)q.add(i);
        List<Integer> r=new ArrayList<>();
        while(!q.isEmpty()){
            if(q.size()>1)unique=false;
            int v=q.remove();
            r.add(v);
            c++;
            z=Math.max(z,h[v]+1);
            for(int u:a[v]){
                h[u]=Math.max(h[u],h[v]+1);
                w[u]=(w[u]+w[v])%1000000007;
                if(--d[u]==0)q.add(u);
            }
        }
        return c==n&&unique;
    }

    // 138 · Parallel semesters — Return minimum unit semesters with unlimited parallelism or -1 for a cycle.
    public static Object p138(int[][] a){
        int n=a.length,c=0,z=0;
        boolean unique=true;
        int[] d=new int[n],h=new int[n];
        long[] w=new long[n];
        w[0]=1;
        for(int[] row:a)for(int u:row)d[u]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++)if(d[i]==0)q.add(i);
        List<Integer> r=new ArrayList<>();
        while(!q.isEmpty()){
            if(q.size()>1)unique=false;
            int v=q.remove();
            r.add(v);
            c++;
            z=Math.max(z,h[v]+1);
            for(int u:a[v]){
                h[u]=Math.max(h[u],h[v]+1);
                w[u]=(w[u]+w[v])%1000000007;
                if(--d[u]==0)q.add(u);
            }
        }
        return c==n?z:-1;
    }

    // 139 · DAG path count — Return number of directed paths from 0 to V−1 modulo 1000000007 or -1 for any cycle.
    public static Object p139(int[][] a){
        int n=a.length,c=0,z=0;
        boolean unique=true;
        int[] d=new int[n],h=new int[n];
        long[] w=new long[n];
        w[0]=1;
        for(int[] row:a)for(int u:row)d[u]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++)if(d[i]==0)q.add(i);
        List<Integer> r=new ArrayList<>();
        while(!q.isEmpty()){
            if(q.size()>1)unique=false;
            int v=q.remove();
            r.add(v);
            c++;
            z=Math.max(z,h[v]+1);
            for(int u:a[v]){
                h[u]=Math.max(h[u],h[v]+1);
                w[u]=(w[u]+w[v])%1000000007;
                if(--d[u]==0)q.add(u);
            }
        }
        return c==n?w[n-1]:-1;
    }

    // 140 · Eventual safe nodes — Return vertices in ascending order from which every walk eventually terminates.
    public static Object p140(int[][] a){
        int n=a.length;
        List<List<Integer>> b=new ArrayList<>();
        for(int i=0;i<n;i++)b.add(new ArrayList<>());
        int[] d=new int[n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++){
            d[i]=a[i].length;
            if(d[i]==0)q.add(i);
            for(int u:a[i])b.get(u).add(i);
        }
        while(!q.isEmpty()){
            int v=q.remove();
            for(int u:b.get(v))if(--d[u]==0)q.add(u);
        }
        List<Integer> r=new ArrayList<>();
        for(int i=0;i<n;i++)if(d[i]==0)r.add(i);
        return r;
    }

    // 141 · Dijkstra distance — Return the minimum total cost between 0 and V−1. Use -1 if impossible. Singleton costs 0.
    public static Object p141(int[][] a){
        int n=a.length,inf=1000000000,seen=0,sum=0,peak=0;
        int[] d=new int[n];
        boolean[] b=new boolean[n];
        Arrays.fill(d,inf);
        d[0]=0;
        for(int i=0;i<n;i++){
            int v=-1;
            for(int j=0;j<n;j++)if(!b[j]&&(v<0||d[j]<d[v]))v=j;
            if(v<0||d[v]==inf)break;
            b[v]=true;
            seen++;
            sum+=d[v];
            peak=Math.max(peak,d[v]);
            for(int u=0;u<n;u++)if(!b[u]&&a[v][u]>0)d[u]=Math.min(d[u],d[v]+a[v][u]);
        }
        return d[n-1]==inf?-1:d[n-1];
    }

    // 142 · Minimum bottleneck — Return the smallest possible largest edge on a path from 0 to V−1. Use -1 if impossible. Singleton costs 0.
    public static Object p142(int[][] a){
        int n=a.length,inf=1000000000,seen=0,sum=0,peak=0;
        int[] d=new int[n];
        boolean[] b=new boolean[n];
        Arrays.fill(d,inf);
        d[0]=0;
        for(int i=0;i<n;i++){
            int v=-1;
            for(int j=0;j<n;j++)if(!b[j]&&(v<0||d[j]<d[v]))v=j;
            if(v<0||d[v]==inf)break;
            b[v]=true;
            seen++;
            sum+=d[v];
            peak=Math.max(peak,d[v]);
            for(int u=0;u<n;u++)if(!b[u]&&a[v][u]>0)d[u]=Math.min(d[u],Math.max(d[v],a[v][u]));
        }
        return d[n-1]==inf?-1:d[n-1];
    }

    // 143 · Network installation — Return the minimum spanning tree cost. Use -1 if impossible. Singleton costs 0.
    public static Object p143(int[][] a){
        int n=a.length,inf=1000000000,seen=0,sum=0,peak=0;
        int[] d=new int[n];
        boolean[] b=new boolean[n];
        Arrays.fill(d,inf);
        d[0]=0;
        for(int i=0;i<n;i++){
            int v=-1;
            for(int j=0;j<n;j++)if(!b[j]&&(v<0||d[j]<d[v]))v=j;
            if(v<0||d[v]==inf)break;
            b[v]=true;
            seen++;
            sum+=d[v];
            peak=Math.max(peak,d[v]);
            for(int u=0;u<n;u++)if(!b[u]&&a[v][u]>0)d[u]=Math.min(d[u],a[v][u]);
        }
        return seen==n?sum:-1;
    }

    // 144 · Connectivity threshold — Return the smallest edge limit making the graph connected. Use -1 if impossible. Singleton costs 0.
    public static Object p144(int[][] a){
        int n=a.length,inf=1000000000,seen=0,sum=0,peak=0;
        int[] d=new int[n];
        boolean[] b=new boolean[n];
        Arrays.fill(d,inf);
        d[0]=0;
        for(int i=0;i<n;i++){
            int v=-1;
            for(int j=0;j<n;j++)if(!b[j]&&(v<0||d[j]<d[v]))v=j;
            if(v<0||d[v]==inf)break;
            b[v]=true;
            seen++;
            sum+=d[v];
            peak=Math.max(peak,d[v]);
            for(int u=0;u<n;u++)if(!b[u]&&a[v][u]>0)d[u]=Math.min(d[u],a[v][u]);
        }
        return seen==n?peak:-1;
    }

    // 145 · Furthest delivery — Return the maximum among minimum total costs from 0 to every vertex. Use -1 if impossible. Singleton costs 0.
    public static Object p145(int[][] a){
        int n=a.length,inf=1000000000,seen=0,sum=0,peak=0;
        int[] d=new int[n];
        boolean[] b=new boolean[n];
        Arrays.fill(d,inf);
        d[0]=0;
        for(int i=0;i<n;i++){
            int v=-1;
            for(int j=0;j<n;j++)if(!b[j]&&(v<0||d[j]<d[v]))v=j;
            if(v<0||d[v]==inf)break;
            b[v]=true;
            seen++;
            sum+=d[v];
            peak=Math.max(peak,d[v]);
            for(int u=0;u<n;u++)if(!b[u]&&a[v][u]>0)d[u]=Math.min(d[u],d[v]+a[v][u]);
        }
        return seen==n?peak:-1;
    }

    // 146 · Components — Ignore costs. Return the number of connected components.
    public static Object p146(int[][] a){
        int n=a.length,c=n,extra=0,best=1,pairs=n*(n-1)/2;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        class F{
            int root(int x){
                while(d[x]>=0)x=d[x];
                return x;
            }
        }
        F f=new F();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(a[i][j]>0){
            int x=f.root(i),y=f.root(j);
            if(x==y)extra++;
            else{
                if(d[x]>d[y]){
                    int z=x;
                    x=y;
                    y=z;
                }
                pairs-=d[x]*d[y];
                d[x]+=d[y];
                d[y]=x;
                c--;
                best=Math.max(best,-d[x]);
            }
        }
        return c;
    }

    // 147 · Redundant cables — Ignore costs. Return the maximum number of edges removable without changing connectivity.
    public static Object p147(int[][] a){
        int n=a.length,c=n,extra=0,best=1,pairs=n*(n-1)/2;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        class F{
            int root(int x){
                while(d[x]>=0)x=d[x];
                return x;
            }
        }
        F f=new F();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(a[i][j]>0){
            int x=f.root(i),y=f.root(j);
            if(x==y)extra++;
            else{
                if(d[x]>d[y]){
                    int z=x;
                    x=y;
                    y=z;
                }
                pairs-=d[x]*d[y];
                d[x]+=d[y];
                d[y]=x;
                c--;
                best=Math.max(best,-d[x]);
            }
        }
        return extra;
    }

    // 148 · Disconnected pairs — Ignore costs. Return the number of unordered vertex pairs with no path.
    public static Object p148(int[][] a){
        int n=a.length,c=n,extra=0,best=1,pairs=n*(n-1)/2;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        class F{
            int root(int x){
                while(d[x]>=0)x=d[x];
                return x;
            }
        }
        F f=new F();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(a[i][j]>0){
            int x=f.root(i),y=f.root(j);
            if(x==y)extra++;
            else{
                if(d[x]>d[y]){
                    int z=x;
                    x=y;
                    y=z;
                }
                pairs-=d[x]*d[y];
                d[x]+=d[y];
                d[y]=x;
                c--;
                best=Math.max(best,-d[x]);
            }
        }
        return pairs;
    }

    // 149 · Largest network — Ignore costs. Return the size of the largest connected component.
    public static Object p149(int[][] a){
        int n=a.length,c=n,extra=0,best=1,pairs=n*(n-1)/2;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        class F{
            int root(int x){
                while(d[x]>=0)x=d[x];
                return x;
            }
        }
        F f=new F();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(a[i][j]>0){
            int x=f.root(i),y=f.root(j);
            if(x==y)extra++;
            else{
                if(d[x]>d[y]){
                    int z=x;
                    x=y;
                    y=z;
                }
                pairs-=d[x]*d[y];
                d[x]+=d[y];
                d[y]=x;
                c--;
                best=Math.max(best,-d[x]);
            }
        }
        return best;
    }

    // 150 · Rewire operations — Ignore costs. Return the minimum existing cables to relocate to connect all vertices, or -1 if impossible.
    public static Object p150(int[][] a){
        int n=a.length,c=n,extra=0,best=1,pairs=n*(n-1)/2;
        int[] d=new int[n];
        Arrays.fill(d,-1);
        class F{
            int root(int x){
                while(d[x]>=0)x=d[x];
                return x;
            }
        }
        F f=new F();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++)if(a[i][j]>0){
            int x=f.root(i),y=f.root(j);
            if(x==y)extra++;
            else{
                if(d[x]>d[y]){
                    int z=x;
                    x=y;
                    y=z;
                }
                pairs-=d[x]*d[y];
                d[x]+=d[y];
                d[y]=x;
                c--;
                best=Math.max(best,-d[x]);
            }
        }
        return extra>=c-1?c-1:-1;
    }

    // 151 · Islands — Treat 1 as land. Return the number of connected land regions, or 0 without land.
    public static Object p151(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return count;
    }

    // 152 · Maximum island — Treat 1 as land. Return the area of the largest region, or 0 without land.
    public static Object p152(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return best;
    }

    // 153 · Enclaves — Treat 1 as land. Return the total land area unable to reach any boundary, or 0 without land.
    public static Object p153(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return inside;
    }

    // 154 · Closed regions — Treat 1 as land. Return the number of land regions entirely off the boundary, or 0 without land.
    public static Object p154(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return closed;
    }

    // 155 · Coastline — Treat 1 as land. Return the total land perimeter including holes, or 0 without land.
    public static Object p155(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return per;
    }

    // 156 · Largest perimeter — Treat 1 as land. Return the maximum individual region perimeter, or 0 without land.
    public static Object p156(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return peak;
    }

    // 157 · Isolated cells — Treat 1 as land. Return the number of land cells without land neighbors, or 0 without land.
    public static Object p157(int[][] a){
        int m=a.length,n=a[0].length,count=0,best=0,inside=0,closed=0,per=0,peak=0,single=0;
        int[] d={
        0,1,0,-1,0}
        ;
        boolean[][] b=new boolean[m][n];
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<m;i++)for(int j=0;j<n;j++)if(a[i][j]==1&&!b[i][j]){
            count++;
            int size=0,p=0;
            boolean edge=false;
            b[i][j]=true;
            q.add(i*n+j);
            while(!q.isEmpty()){
                int v=q.remove(),x=v/n,y=v%n;
                size++;
                if(x==0||x==m-1||y==0||y==n-1)edge=true;
                for(int k=0;k<4;k++){
                    int u=x+d[k],w=y+d[k+1];
                    if(u<0||w<0||u>=m||w>=n||a[u][w]==0)p++;
                    else if(!b[u][w]){
                        b[u][w]=true;
                        q.add(u*n+w);
                    }
                }
            }
            if(!edge){
                inside+=size;
                closed++;
            }
            if(size==1)single++;
            per+=p;
            best=Math.max(best,size);
            peak=Math.max(peak,p);
        }
        return single;
    }

    // 158 · Obstacle paths — Return the number of right/down paths between opposite corners avoiding 1, modulo 1000000007.
    public static Object p158(int[][] a){
        int n=a[0].length,best=0;
        int[] d=new int[n];
        for(int i=0;i<a.length;i++){
            int diag=0;
            for(int j=0;j<n;j++){
                int up=d[j],left=j==0?0:d[j-1];
                d[j]=a[i][j]==1?0:i+j==0?1:(up+left)%1000000007;
                diag=up;
                best=Math.max(best,d[j]);
            }
        }
        return d[n-1];
    }

    // 159 · Minimum toll — Return the smallest sum along any right/down path from top left to bottom right including endpoints.
    public static Object p159(int[][] a){
        int n=a[0].length,best=0;
        int[] d=new int[n];
        for(int i=0;i<a.length;i++){
            int diag=0;
            for(int j=0;j<n;j++){
                int up=d[j],left=j==0?0:d[j-1];
                d[j]=a[i][j]+(i+j==0?0:i==0?left:j==0?up:Math.min(up,left));
                diag=up;
                best=Math.max(best,d[j]);
            }
        }
        return d[n-1];
    }

    // 160 · Largest square — Return the area of the largest square containing only ones.
    public static Object p160(int[][] a){
        int n=a[0].length,best=0;
        int[] d=new int[n];
        for(int i=0;i<a.length;i++){
            int diag=0;
            for(int j=0;j<n;j++){
                int up=d[j],left=j==0?0:d[j-1];
                d[j]=a[i][j]==0?0:1+Math.min(diag,Math.min(left,up));
                diag=up;
                best=Math.max(best,d[j]);
            }
        }
        return best*best;
    }

    // 161 · Subset sum — Return whether a subset totals k.
    public static Object p161(int[] a, int k){
        int[] d=new int[k+1];
        d[0]=1;
        for(int x:a){
            for(int j=k;j>=x;j--)d[j]=d[j]|d[j-x];
        }
        return d[k]==1;
    }

    // 162 · Subset multiplicity — Return number of subsets totaling k. Reduce counts modulo 1000000007.
    public static Object p162(int[] a, int k){
        int[] d=new int[k+1];
        d[0]=1;
        for(int x:a){
            for(int j=k;j>=x;j--)d[j]=(d[j]+d[j-x])%1000000007;
        }
        return d[k];
    }

    // 163 · Coin combinations — Return number of unordered ways to reach k with unlimited copies. Reduce counts modulo 1000000007.
    public static Object p163(int[] a, int k){
        int[] d=new int[k+1];
        d[0]=1;
        for(int x:a){
            for(int j=x;j<=k;j++)d[j]=(d[j]+d[j-x])%1000000007;
        }
        return d[k];
    }

    // 164 · Ordered sums — Return number of ordered sequences totaling k with unlimited copies. Reduce counts modulo 1000000007.
    public static Object p164(int[] a, int k){
        int[] d=new int[k+1];
        d[0]=1;
        for(int j=1;j<=k;j++){
            for(int x:a)if(x<=j)d[j]=(d[j]+d[j-x])%1000000007;
        }
        return d[k];
    }

    // 165 · Closest packed weight — Return largest subset sum ≤ k.
    public static Object p165(int[] a, int k){
        int[] d=new int[k+1];
        for(int x:a){
            for(int j=k;j>=x;j--)d[j]=Math.max(d[j],x+d[j-x]);
        }
        return d[k];
    }

    // 166 · Fewest coins — Return minimum number of coins totaling k with unlimited reuse or -1.
    public static Object p166(int[] a, int k){
        int[] d=new int[k+1];
        Arrays.fill(d,k+1);
        d[0]=0;
        for(int x:a){
            for(int j=x;j<=k;j++)d[j]=Math.min(d[j],1+d[j-x]);
        }
        return d[k]>k?-1:d[k];
    }

    // 167 · Fewest distinct items — Return minimum subset size totaling k or -1.
    public static Object p167(int[] a, int k){
        int[] d=new int[k+1];
        Arrays.fill(d,k+1);
        d[0]=0;
        for(int x:a){
            for(int j=k;j>=x;j--)d[j]=Math.min(d[j],1+d[j-x]);
        }
        return d[k]>k?-1:d[k];
    }

    // 168 · Most distinct items — Return maximum subset size totaling k or -1.
    public static Object p168(int[] a, int k){
        int[] d=new int[k+1];
        Arrays.fill(d,-100000);
        d[0]=0;
        for(int x:a){
            for(int j=k;j>=x;j--)d[j]=Math.max(d[j],1+d[j-x]);
        }
        return Math.max(-1,d[k]);
    }

    // 169 · House robber — Maximize the sum of nonadjacent entries. Ignore k.
    public static Object p169(int[] a, int k){
        int l=0,r=0;
        for(int x:a){
            int h=Math.max(r,l+x);
            l=r;
            r=h;
        }
        return r;
    }

    // 170 · Longest increasing subsequence — Find the longest strictly increasing subsequence length. Ignore k.
    public static Object p170(int[] a, int k){
        int[] d=new int[a.length];
        int r=0;
        for(int x:a){
            int i=Arrays.binarySearch(d,0,r,x);
            if(i<0)i=-i-1;
            d[i]=x;
            if(i==r)r++;
        }
        return r;
    }

    // 171 · Permutations — List permutations of digits 1 through n.
    public static Object p171(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=1;x<=n;x++){
                    if(b.indexOf(""+x)<0){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 172 · Derangements — List permutations of 1..n with no digit in its own one-based position.
    public static Object p172(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=1;x<=n;x++){
                    if(x!=i+1&&b.indexOf(""+x)<0){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 173 · Beautiful arrangements — List permutations where each digit divides its one-based position or vice versa.
    public static Object p173(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=1;x<=n;x++){
                    if((x%(i+1)==0||(i+1)%x==0)&&b.indexOf(""+x)<0){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 174 · N queens — List safe arrangements on an n×n board as one column digit per row.
    public static Object p174(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            boolean safe(int i,int x){
                for(int j=0;j<i;j++){
                    int z=Math.abs(x-(b.charAt(j)-48));
                    if(z==0||z==i-j)return false;
                }
                return true;
            }
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=1;x<=n;x++){
                    if(safe(i,x)){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 175 · No neighboring ones — List all length-n binary strings with no adjacent ones.
    public static Object p175(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=0;x<2;x++){
                    if(x==0||i==0||b.charAt(i-1)=='0'){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 176 · Binary combinations — List all length-n binary strings with exactly floor(n/2) ones.
    public static Object p176(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                int ones=0;
                for(int j=0;j<i;j++)if(b.charAt(j)=='1')ones++;
                for(int x=0;x<2;x++){
                    if(ones+x<=n/2&&ones+x+n-i-1>=n/2){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 177 · Prefix ballots — List all length-n binary strings with at least as many ones as zeros in every prefix.
    public static Object p177(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                int ones=0;
                for(int j=0;j<i;j++)if(b.charAt(j)=='1')ones++;
                for(int x=0;x<2;x++){
                    if(2*(ones+x)>=i+1){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 178 · No triples — List all length-n binary strings with no run of three identical bits.
    public static Object p178(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=0;x<2;x++){
                    if(i<2||b.charAt(i-1)!=48+x||b.charAt(i-2)!=48+x){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 179 · Balanced parentheses — Generate every well-formed string of n pairs.
    public static Object p179(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            void go(){
                int i=b.length();
                if(i==2*n){
                    r.add(b.toString());
                    return;
                }
                int opens=0;
                for(int j=0;j<i;j++)if(b.charAt(j)=='(')opens++;for(char x='(';x<=')';x++){
                    if(x=='('?opens<n:2*opens>i){
                    b.append(x);go();b.setLength(i);}
                }
            }
        }
    new F().go();return r;}

    // 180 · Integer partitions — List nondecreasing digit strings summing to n.
    public static Object p180(int n){
        List<String> r=new ArrayList<>();
        StringBuilder b=new StringBuilder();
        class F{
            int total(){
                int h=0;
                for(int j=0;j<b.length();j++)h+=b.charAt(j)-48;
                return h;
            }
            void go(){
                int i=b.length();
                if(total()==n){
                    r.add(b.toString());
                    return;
                }
                for(int x=i==0?1:b.charAt(i-1)-48;x<=n-total();x++){
                    if(true){
                        b.append(x);
                        go();
                        b.setLength(i);
                    }
                }
            }
        }
        new F().go();
        return r;
    }

    // 181 · Kth largest — Return the kth largest value with multiplicities.
    public static Object p181(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>();
        int sum=0;
        for(int x:a){
            sum+=x;
            q.add(x);
            if(q.size()>k)sum-=q.remove();
        }
        return q.peek();
    }

    // 182 · Sum of k largest — Return the sum of the k largest entries.
    public static Object p182(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>();
        int sum=0;
        for(int x:a){
            sum+=x;
            q.add(x);
            if(q.size()>k)sum-=q.remove();
        }
        return sum;
    }

    // 183 · Kth smallest — Return the kth smallest value with multiplicities.
    public static Object p183(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>(Comparator.reverseOrder());
        int sum=0;
        for(int x:a){
            sum+=x;
            q.add(x);
            if(q.size()>k)sum-=q.remove();
        }
        return q.peek();
    }

    // 184 · Sum of k smallest — Return the sum of the k smallest entries.
    public static Object p184(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>(Comparator.reverseOrder());
        int sum=0;
        for(int x:a){
            sum+=x;
            q.add(x);
            if(q.size()>k)sum-=q.remove();
        }
        return sum;
    }

    // 185 · Running lower median — Return the lower median after each arrival. Ignore k.
    public static Object p185(int[] a, int k){
        PriorityQueue<Integer> l=new PriorityQueue<>(Comparator.reverseOrder()),h=new PriorityQueue<>();
        List<Integer> r=new ArrayList<>();
        for(int x:a){
            l.add(x);
            h.add(l.remove());
            if(h.size()>l.size())l.add(h.remove());
            r.add(l.peek());
        }
        return r;
    }

    // 186 · Connect ropes — Return the minimum total cost of joining all ropes. A join costs the combined length. Ignore k.
    public static Object p186(int[] a, int k){
        PriorityQueue<Long> q=new PriorityQueue<>();
        for(int x:a)q.add((long)x);
        long r=0;
        while(q.size()>1){
            long v=q.remove()+q.remove();
            q.add(v);
            r+=v;
        }
        return r;
    }

    // 187 · Stone collisions — Repeatedly smash the two largest stones, reinserting their positive difference. Return final weight or 0. Ignore k.
    public static Object p187(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>(Comparator.reverseOrder());
        for(int x:a)q.add(x);
        while(q.size()>1){
            int d=q.remove()-q.remove();
            if(d>0)q.add(d);
        }
        return q.isEmpty()?0:q.peek();
    }

    // 188 · Worker completion — Assign jobs in order to the earliest available of k identical workers. Return finish time.
    public static Object p188(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>();
        for(int i=0;i<k;i++)q.add(0);
        int r=0;
        for(int x:a){
            int v=q.remove()+x;
            q.add(v);
            r=Math.max(r,v);
        }
        return r;
    }

    // 189 · K-step path — Maximize collected sum jumping 1..k positions from first to last including endpoints.
    public static Object p189(int[] a, int k){
        Deque<int[]> q=new ArrayDeque<>();
        int r=0;
        for(int i=0;i<a.length;i++){
            while(!q.isEmpty()&&q.peek()[0]<i-k)q.remove();
            r=a[i]+(q.isEmpty()?0:q.peek()[1]);
            while(!q.isEmpty()&&q.peekLast()[1]<=r)q.removeLast();
            q.add(new int[]{
            i,r}
            );
        }
        return r;
    }

    // 190 · Gifts after reductions — Perform k operations replacing the largest value by its floor square root. Return the remaining sum.
    public static Object p190(int[] a, int k){
        PriorityQueue<Integer> q=new PriorityQueue<>(Comparator.reverseOrder());
        for(int x:a)q.add(x);
        while(k-->0){
            int x=q.remove();
            q.add((int)Math.sqrt(x));
        }
        return q.stream().mapToInt(x->x).sum();
    }

    // 191 · LRU cache misses — Count misses with capacity k. Every miss inserts. Evict least recently accessed.
    public static Object p191(int[] a, int k){
        Map<Integer,Integer> m=new LinkedHashMap<>(16,0.75f,true);
        int r=0;
        for(int x:a){
            if(m.put(x,x)==null)r++;
            if(m.size()>k)m.remove(m.keySet().iterator().next());
        }
        return r;
    }

    // 192 · LFU cache misses — Count misses at capacity k. Evict the least frequent resident, then least recent. Reload resets frequency to 1.
    public static Object p192(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        Map<Integer,LinkedHashSet<Integer>> b=new HashMap<>();
        int low=0,r=0;
        for(int x:a){
            int c=m.getOrDefault(x,0);
            if(c==0){
                r++;
                if(m.size()==k){
                    Set<Integer> q=b.get(low);
                    int y=q.iterator().next();
                    q.remove(y);
                    m.remove(y);
                    if(q.isEmpty())b.remove(low);
                }
                low=1;
            }
            else{
                Set<Integer> q=b.get(c);
                q.remove(x);
                if(q.isEmpty()){
                    b.remove(c);
                    if(low==c)low++;
                }
            }
            m.put(x,c+1);
            b.computeIfAbsent(c+1,j->new LinkedHashSet<>()).add(x);
        }
        return r;
    }

    // 193 · FIFO cache misses — Count misses at capacity k. Hits leave insertion order unchanged. Evict the oldest insertion.
    public static Object p193(int[] a, int k){
        Set<Integer> m=new LinkedHashSet<>();
        int r=0;
        for(int x:a){
            if(m.add(x))r++;
            if(m.size()>k)m.remove(m.iterator().next());
        }
        return r;
    }

    // 194 · Debounce stream — Emit a key only if it was absent from the preceding k arrivals, including suppressed arrivals.
    public static Object p194(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        List<Integer> r=new ArrayList<>();
        for(int i=0;i<a.length;i++){
            int x=a[i];
            if(!m.containsKey(x))r.add(x);
            m.merge(x,1,Integer::sum);
            if(i>=k&&m.merge(a[i-k],-1,Integer::sum)==0)m.remove(a[i-k]);
        }
        return r;
    }

    // 195 · Per-key quota — Accept at most k requests per key over the whole stream. Return the accepted count.
    public static Object p195(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        int r=0;
        for(int x:a){
            if(m.getOrDefault(x,0)<k){
                m.merge(x,1,Integer::sum);
                r++;
            }
        }
        return r;
    }

    // 196 · First nonrepeating stream — After each arrival return the earliest key seen exactly once, or -1. Ignore k.
    public static Object p196(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        Deque<Integer> q=new ArrayDeque<>();
        List<Integer> r=new ArrayList<>();
        for(int x:a){
            if(m.merge(x,1,Integer::sum)==1)q.add(x);
            while(!q.isEmpty()&&m.get(q.peek())>1)q.remove();
            r.add(q.isEmpty()?-1:q.peek());
        }
        return r;
    }

    // 197 · Queue using stacks — Return FIFO removal results using only two stacks.
    public static Object p197(int[] a, int k){
        Deque<Integer> l=new ArrayDeque<>(),h=new ArrayDeque<>();
        List<Integer> r=new ArrayList<>();
        for(int x:a){
            if(x>0)l.push(x);
            else{
                if(h.isEmpty())while(!l.isEmpty())h.push(l.pop());
                r.add(h.isEmpty()?-1:h.pop());
            }
        }
        return r;
    }

    // 198 · Minimum stack — On zero report the current minimum then pop the most recently inserted item. Return reports.
    public static Object p198(int[] a, int k){
        Deque<Integer> q=new ArrayDeque<>();
        List<Integer> r=new ArrayList<>();
        for(int x:a){
            if(x>0)q.push(q.isEmpty()?x:Math.min(x,q.peek()));
            else r.add(q.isEmpty()?-1:q.pop());
        }
        return r;
    }

    // 199 · Frequency stack — Remove the most frequent live value, breaking ties by latest occurrence. Return removed values.
    public static Object p199(int[] a, int k){
        Map<Integer,Integer> m=new HashMap<>();
        Map<Integer,Deque<Integer>> b=new HashMap<>();
        int h=0;
        List<Integer> r=new ArrayList<>();
        for(int x:a){
            if(x>0){
                int z=m.merge(x,1,Integer::sum);
                h=Math.max(z,h);
                b.computeIfAbsent(z,j->new ArrayDeque<>()).push(x);
            }
            else if(h==0)r.add(-1);
            else{
                int y=b.get(h).pop();
                m.merge(y,-1,Integer::sum);
                r.add(y);
                if(b.get(h).isEmpty())h--;
            }
        }
        return r;
    }

    // 200 · Double-ended priority — On successive zero commands remove the smallest, then largest, alternating even on underflow. Return results.
    public static Object p200(int[] a, int k){
        TreeMap<Integer,Integer> m=new TreeMap<>();
        List<Integer> r=new ArrayList<>();
        boolean small=true;
        for(int x:a){
            if(x>0)m.merge(x,1,Integer::sum);
            else{
                int y=m.isEmpty()?-1:small?m.firstKey():m.lastKey();
                r.add(y);
                if(y!=-1&&m.merge(y,-1,Integer::sum)==0)m.remove(y);
                small=!small;
            }
        }
        return r;
    }
    static void check(int id, Object got, String want) {
        if (!String.valueOf(got).equals(want)) throw new AssertionError(id+" got "+got+" expected "+want);
    }
    static void exhaustive() {
        int tests=0;
        for(int n=1;n<=6;n++) for(int mask=0;mask<(1<<(2*n));mask++){
            int[] a=new int[n];
            for(int i=0;i<n;i++) a[i]=(mask>>(2*i))&3;
            for(int k=1;k<=n;k++){
                int[] best=new int[12];
                for(int l=0;l<n;l++){
                    int[] f=new int[4];
                    int odd=0,sum=0,distinct=0,copies=0,lo=4,hi=-1;
                    for(int h=l;h<n;h++){
                        int x=a[h];
                        sum+=x;
                        odd+=x%2;
                        if(++f[x]==1)distinct++;
                        copies=Math.max(copies,f[x]);
                        lo=Math.min(lo,x);
                        hi=Math.max(hi,x);
                        boolean[] ok={sum<=k,distinct<=k,odd<=k,copies==1,copies<=k,hi-lo<=k};
                        for(int j=0;j<6;j++)if(ok[j]){
                            best[2*j]=Math.max(best[2*j],h-l+1);
                            best[2*j+1]++;
                        }
                    }
                }
                Object[] got={p021(a,k),p022(a,k),p023(a,k),p024(a,k),p025(a,k),p026(a,k),
                              p027(a,k),p028(a,k),p029(a,k),p030(a,k),p031(a,k),p032(a,k)};
                for(int j=0;j<12;j++)check(j+21,got[j],""+best[j]);
                tests+=12;
            }
        }
        System.out.println(tests+" exhaustive window comparisons passed.");
    }
    public static void main(String[] args) {
        check(1, p001(new int[]{3,-2,4,-1,2}), "6");
        check(1, p001(new int[]{-5}), "-5");
        check(2, p002(new int[]{3,-2,4,-1,2}), "8");
        check(2, p002(new int[]{-5}), "-5");
        check(2, p002(new int[]{5,-3,5}), "10");
        check(3, p003(new int[]{3,-2,4,-1,2}), "6");
        check(3, p003(new int[]{-5}), "0");
        check(3, p003(new int[]{9,5,1}), "0");
        check(4, p004(new int[]{3,-2,4,-1,2}), "9");
        check(4, p004(new int[]{-5}), "0");
        check(5, p005(new int[]{3,-2,4,-1,2}), "2");
        check(5, p005(new int[]{-5}), "1");
        check(6, p006(new int[]{3,-2,4,-1,2}), "5");
        check(6, p006(new int[]{-5}), "1");
        check(7, p007(new int[]{3,-2,4,-1,2}), "2");
        check(7, p007(new int[]{-5}), "0");
        check(8, p008(new int[]{3,-2,4,-1,2}), "0");
        check(8, p008(new int[]{-5}), "5");
        check(9, p009(new int[]{3,-2,4,-1,2}), "0");
        check(9, p009(new int[]{-5}), "1");
        check(9, p009(new int[]{1,2,3,2}), "0");
        check(10, p010(new int[]{3,-2,4,-1,2}), "3");
        check(10, p010(new int[]{-5}), "null");
        check(11, p011(new int[]{2,1,2,-1,1}), "[0, 1]");
        check(11, p011(new int[]{0}), "null");
        check(11, p011(new int[]{1,1,2}), "[0, 2]");
        check(12, p012(new int[]{2,1,2,-1,1}), "4");
        check(12, p012(new int[]{0}), "0");
        check(13, p013(new int[]{2,1,2,-1,1}), "2");
        check(13, p013(new int[]{0}), "-1");
        check(14, p014(new int[]{2,1,2,-1,1}), "-1");
        check(14, p014(new int[]{0}), "0");
        check(15, p015(new int[]{2,1,2,-1,1}), "2");
        check(15, p015(new int[]{0}), "1");
        check(15, p015(new int[]{100,4,200,1,3,2}), "4");
        check(16, p016(new int[]{2,1,2,-1,1}), "3");
        check(16, p016(new int[]{0}), "0");
        check(17, p017(new int[]{2,1,2,-1,1}), "4");
        check(17, p017(new int[]{0}), "0");
        check(18, p018(new int[]{2,1,2,-1,1}), "1");
        check(18, p018(new int[]{0}), "1");
        check(19, p019(new int[]{2,1,2,-1,1}), "4");
        check(19, p019(new int[]{0}), "1");
        check(20, p020(new int[]{2,1,2,-1,1}), "2");
        check(20, p020(new int[]{0}), "1");
        check(20, p020(new int[]{1,-1,1,-1}), "4");
        check(21, p021(new int[]{1,2,1,3,2},2), "1");
        check(21, p021(new int[]{0},1), "1");
        check(22, p022(new int[]{1,2,1,3,2},2), "4");
        check(22, p022(new int[]{0},1), "1");
        check(23, p023(new int[]{1,2,1,3,2},2), "3");
        check(23, p023(new int[]{0},1), "1");
        check(24, p024(new int[]{1,2,1,3,2},2), "10");
        check(24, p024(new int[]{0},1), "1");
        check(25, p025(new int[]{1,2,1,3,2},2), "4");
        check(25, p025(new int[]{0},1), "1");
        check(26, p026(new int[]{1,2,1,3,2},2), "13");
        check(26, p026(new int[]{0},1), "1");
        check(27, p027(new int[]{1,2,1,3,2},2), "3");
        check(27, p027(new int[]{0},1), "1");
        check(28, p028(new int[]{1,2,1,3,2},2), "11");
        check(28, p028(new int[]{0},1), "1");
        check(29, p029(new int[]{1,2,1,3,2},2), "5");
        check(29, p029(new int[]{0},1), "1");
        check(30, p030(new int[]{1,2,1,3,2},2), "15");
        check(30, p030(new int[]{0},1), "1");
        check(31, p031(new int[]{1,2,1,3,2},2), "5");
        check(31, p031(new int[]{0},1), "1");
        check(32, p032(new int[]{1,2,1,3,2},2), "15");
        check(32, p032(new int[]{0},1), "1");
        check(33, p033(new int[]{1,2,1,3,2},2), "5");
        check(33, p033(new int[]{0},1), "0");
        check(34, p034(new int[]{1,2,1,3,2},2), "3");
        check(34, p034(new int[]{0},1), "0");
        check(35, p035(new int[]{1,2,1,3,2},2), "2");
        check(35, p035(new int[]{0},1), "0");
        check(36, p036(new int[]{1,2,1,3,2},2), "1");
        check(36, p036(new int[]{0},1), "0");
        check(37, p037(new int[]{1,2,1,3,2},2), "1");
        check(37, p037(new int[]{0},1), "0");
        check(38, p038(new int[]{1,2,1,3,2},2), "[2, 2, 2, 2]");
        check(38, p038(new int[]{0},1), "[1]");
        check(39, p039(new int[]{1,2,1,3,2},2), "[2, 2, 3, 3]");
        check(39, p039(new int[]{0},1), "[0]");
        check(40, p040(new int[]{1,2,1,3,2},2), "[1, 1, 1, 2]");
        check(40, p040(new int[]{0},1), "[0]");
        check(40, p040(new int[]{3,3,1,4,4},3), "[1, 1, 1]");
        check(41, p041(new int[]{1,2,2,4,8},2), "1");
        check(41, p041(new int[]{},3), "-1");
        check(42, p042(new int[]{1,2,2,4,8},2), "2");
        check(42, p042(new int[]{},3), "-1");
        check(43, p043(new int[]{1,2,2,4,8},2), "0");
        check(43, p043(new int[]{},3), "-1");
        check(44, p044(new int[]{1,2,2,4,8},2), "3");
        check(44, p044(new int[]{},3), "-1");
        check(45, p045(new int[]{1,2,2,4,8},2), "1");
        check(45, p045(new int[]{},3), "0");
        check(46, p046(new int[]{1,2,2,4,8},2), "2");
        check(46, p046(new int[]{},3), "0");
        check(47, p047(new int[]{1,2,2,4,8},2), "3");
        check(47, p047(new int[]{},3), "0");
        check(48, p048(new int[]{1,2,2,4,8},2), "2");
        check(48, p048(new int[]{},3), "-1");
        check(49, p049(new int[]{1,2,2,4,8},2), "0");
        check(49, p049(new int[]{},3), "-1");
        check(50, p050(new int[]{1,2,2,4,8},2), "0");
        check(50, p050(new int[]{},3), "0");
        check(51, p051(new int[]{3,6,7,11},4), "11");
        check(51, p051(new int[]{1},1), "1");
        check(51, p051(new int[]{3,6,7,11},8), "4");
        check(52, p052(new int[]{3,6,7,11},4), "4");
        check(52, p052(new int[]{1},1), "1");
        check(53, p053(new int[]{3,6,7,11},4), "5");
        check(53, p053(new int[]{1},1), "1");
        check(54, p054(new int[]{3,6,7,11},4), "7");
        check(54, p054(new int[]{1},1), "0");
        check(55, p055(new int[]{3,6,7,11},4), "6");
        check(55, p055(new int[]{1},1), "2");
        check(55, p055(new int[]{1,10},3), "4");
        check(56, p056(new int[]{3,6,7,11},4), "11");
        check(56, p056(new int[]{1},1), "1");
        check(56, p056(new int[]{5,1,2,7},2), "8");
        check(57, p057(new int[]{3,6,7,11},4), "3");
        check(57, p057(new int[]{1},1), "1");
        check(57, p057(new int[]{5,1,2,7},2), "7");
        check(58, p058(new int[]{3,6,7,11},4), "11");
        check(58, p058(new int[]{1},1), "1");
        check(58, p058(new int[]{4,1,1,2},2), "1");
        check(59, p059(new int[]{3,6,7,11},4), "7");
        check(59, p059(new int[]{1},1), "1");
        check(60, p060(new int[]{3,6,7,11},4), "11");
        check(60, p060(new int[]{1},1), "1");
        check(60, p060(new int[]{1,4,2,3},2), "3");
        check(61, p061(new int[]{3,1,2,2,4}), "[4, 2, 4, 4, -1]");
        check(61, p061(new int[]{5}), "[-1]");
        check(62, p062(new int[]{3,1,2,2,4}), "[-1, -1, 1, 1, 3]");
        check(62, p062(new int[]{5}), "[-1]");
        check(63, p063(new int[]{3,1,2,2,4}), "[4, 1, 2, 1, 0]");
        check(63, p063(new int[]{5}), "[0]");
        check(64, p064(new int[]{3,1,2,2,4}), "[1, 1, 2, 3, 5]");
        check(64, p064(new int[]{5}), "[1]");
        check(65, p065(new int[]{3,1,2,2,4}), "[1, -1, 3, -1, -1]");
        check(65, p065(new int[]{5}), "[-1]");
        check(66, p066(new int[]{3,1,2,2,4}), "[-1, 0, 0, 2, -1]");
        check(66, p066(new int[]{5}), "[-1]");
        check(67, p067(new int[]{3,1,2,2,4}), "6");
        check(67, p067(new int[]{5}), "5");
        check(67, p067(new int[]{2,1,5,6,2,3}), "10");
        check(68, p068(new int[]{3,1,2,2,4}), "25");
        check(68, p068(new int[]{5}), "5");
        check(69, p069(new int[]{3,1,2,2,4}), "43");
        check(69, p069(new int[]{5}), "5");
        check(70, p070(new int[]{3,1,2,2,4}), "4");
        check(70, p070(new int[]{5}), "0");
        check(71, p071(13), "3");
        check(71, p071(0), "0");
        check(72, p072(13), "false");
        check(72, p072(0), "false");
        check(73, p073(13), "1");
        check(73, p073(0), "0");
        check(74, p074(13), "8");
        check(74, p074(0), "0");
        check(75, p075(13), "11");
        check(75, p075(0), "0");
        check(76, p076(13), "9");
        check(76, p076(0), "0");
        check(77, p077(13), "2");
        check(77, p077(0), "0");
        check(78, p078(13), "2");
        check(78, p078(0), "0");
        check(79, p079(13), "2952790016");
        check(79, p079(0), "0");
        check(80, p080(13), "15");
        check(80, p080(0), "0");
        check(81, p081(list(1,2,2,4,5)), "[5, 4, 2, 2, 1]");
        check(81, p081(list()), "null");
        check(82, p082(list(1,2,2,4,5)), "2");
        check(82, p082(list()), "null");
        check(82, p082(list(1,2,3,4)), "3");
        check(83, p083(list(1,2,2,4,5)), "[1, 2, 4, 5]");
        check(83, p083(list()), "null");
        check(84, p084(list(1,2,2,4,5)), "[1, 4, 5]");
        check(84, p084(list()), "null");
        check(85, p085(list(1,2,2,4,5)), "[2, 1, 4, 2, 5]");
        check(85, p085(list()), "null");
        check(86, p086(list(1,2,2,4,5)), "[1, 2, 5, 2, 4]");
        check(86, p086(list()), "null");
        check(87, p087(list(1,2,2,4,5)), "[1, 2, 2, 5]");
        check(87, p087(list()), "null");
        check(88, p088(list(1,2,2,4,5)), "[5, 1, 2, 2, 4]");
        check(88, p088(list()), "null");
        check(89, p089(list(1,2,2,4,5)), "[1, 2, 2, 2, 4, 5]");
        check(89, p089(list()), "[2]");
        check(90, p090(list(1,2,2,4,5)), "[2, 2, 4, 1, 5]");
        check(90, p090(list()), "null");
        check(91, p091(tree()), "3");
        check(91, p091(null), "0");
        check(92, p092(tree()), "3");
        check(92, p092(null), "0");
        check(93, p093(tree()), "3");
        check(93, p093(null), "0");
        check(94, p094(tree()), "1");
        check(94, p094(null), "0");
        check(95, p095(tree()), "20");
        check(95, p095(null), "0");
        check(95, p095(new Tree(-5,new Tree(-3,null,null),null)), "-8");
        check(96, p096(tree()), "3");
        check(96, p096(null), "0");
        check(96, p096(new Tree(1,new Tree(2,new Tree(3,null,null),null),null)), "-1");
        check(97, p097(tree()), "0");
        check(97, p097(null), "1");
        check(98, p098(tree()), "4");
        check(98, p098(null), "0");
        check(99, p099(tree()), "25");
        check(99, p099(null), "0");
        check(99, p099(new Tree(-4,new Tree(-2,null,null),null)), "-2");
        check(100, p100(tree()), "21");
        check(100, p100(null), "0");
        check(101, p101(tree()), "26");
        check(101, p101(null), "0");
        check(102, p102(tree()), "[4, 7, 9]");
        check(102, p102(null), "[]");
        check(103, p103(tree()), "[4, 2, 1]");
        check(103, p103(null), "[]");
        check(104, p104(tree()), "[4, 9, 13]");
        check(104, p104(null), "[]");
        check(105, p105(tree()), "[4, 7, 9]");
        check(105, p105(null), "[]");
        check(106, p106(tree()), "[1, 2, 3]");
        check(106, p106(null), "[]");
        check(107, p107(tree()), "13");
        check(107, p107(null), "0");
        check(108, p108(tree()), "2");
        check(108, p108(null), "-1");
        check(109, p109(tree()), "[4, 7, 2, 1, 3, 9]");
        check(109, p109(null), "[]");
        check(110, p110(tree()), "[[1, 3, 9], [2, 7], [4]]");
        check(110, p110(null), "[]");
        check(111, p111("abacaba"), "7");
        check(111, p111(""), "0");
        check(112, p112("abacaba"), "12");
        check(112, p112(""), "0");
        check(113, p113("abacaba"), "true");
        check(113, p113(""), "true");
        check(113, p113("abc"), "false");
        check(114, p114("abacaba"), "7");
        check(114, p114(""), "0");
        check(115, p115("abacaba"), "abacaba");
        check(115, p115(""), "");
        check(115, p115("abbaca"), "ca");
        check(116, p116("abacaba"), "abc");
        check(116, p116(""), "");
        check(116, p116("cbacdcbc"), "acdb");
        check(117, p117("abacaba"), "3");
        check(117, p117(""), "0");
        check(118, p118("abacaba"), "7");
        check(118, p118(""), "0");
        check(118, p118("abcabc"), "3");
        check(119, p119("abacaba"), "1");
        check(119, p119(""), "0");
        check(120, p120("abacaba"), "[7]");
        check(120, p120(""), "[]");
        check(120, p120("ababcbacadefegdehijhklij"), "[9, 7, 8]");
        check(121, p121("abc","ac"), "2");
        check(121, p121("","a"), "0");
        check(122, p122("abc","ac"), "3");
        check(122, p122("","a"), "1");
        check(123, p123("abc","ac"), "1");
        check(123, p123("","a"), "1");
        check(124, p124("abc","ac"), "1");
        check(124, p124("","a"), "0");
        check(125, p125("abc","ac"), "1");
        check(125, p125("","a"), "1");
        check(126, p126("abc","ac"), "1");
        check(126, p126("","a"), "1");
        check(126, p126("ab","ba"), "1");
        check(127, p127("abc","ac"), "98");
        check(127, p127("","a"), "97");
        check(128, p128("abc","ac"), "1");
        check(128, p128("","a"), "0");
        check(128, p128("babgbag","bag"), "5");
        check(129, p129("abc","ac"), "3");
        check(129, p129("","a"), "0");
        check(130, p130("abc","ac"), "3");
        check(130, p130("","a"), "0");
        check(131, p131(new int[][]{{1,2},{3},{3},{}}), "2");
        check(131, p131(new int[][]{{}}), "0");
        check(131, p131(new int[][]{{1},{0},{}}), "-1");
        check(132, p132(new int[][]{{1,2},{3},{3},{}}), "2");
        check(132, p132(new int[][]{{}}), "1");
        check(132, p132(new int[][]{{1},{0},{}}), "0");
        check(133, p133(new int[][]{{1,2},{3},{3},{}}), "2");
        check(133, p133(new int[][]{{}}), "0");
        check(133, p133(new int[][]{{1},{0},{}}), "-1");
        check(134, p134(new int[][]{{1,2},{3},{3},{}}), "0");
        check(134, p134(new int[][]{{}}), "0");
        check(134, p134(new int[][]{{1},{0},{}}), "1");
        check(135, p135(new int[][]{{1,2},{3},{3},{}}), "true");
        check(135, p135(new int[][]{{}}), "true");
        check(135, p135(new int[][]{{1},{0},{}}), "false");
        check(136, p136(new int[][]{{1,2},{3},{3},{}}), "[0, 1, 2, 3]");
        check(136, p136(new int[][]{{}}), "[0]");
        check(136, p136(new int[][]{{1},{0},{}}), "[]");
        check(137, p137(new int[][]{{1,2},{3},{3},{}}), "false");
        check(137, p137(new int[][]{{}}), "true");
        check(137, p137(new int[][]{{1},{0},{}}), "false");
        check(138, p138(new int[][]{{1,2},{3},{3},{}}), "3");
        check(138, p138(new int[][]{{}}), "1");
        check(138, p138(new int[][]{{1},{0},{}}), "-1");
        check(139, p139(new int[][]{{1,2},{3},{3},{}}), "2");
        check(139, p139(new int[][]{{}}), "1");
        check(139, p139(new int[][]{{1},{0},{}}), "-1");
        check(140, p140(new int[][]{{1,2},{3},{3},{}}), "[0, 1, 2, 3]");
        check(140, p140(new int[][]{{}}), "[0]");
        check(140, p140(new int[][]{{1},{0},{}}), "[2]");
        check(141, p141(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "4");
        check(141, p141(new int[][]{{0}}), "0");
        check(141, p141(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(142, p142(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "2");
        check(142, p142(new int[][]{{0}}), "0");
        check(142, p142(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(143, p143(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "4");
        check(143, p143(new int[][]{{0}}), "0");
        check(143, p143(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(144, p144(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "2");
        check(144, p144(new int[][]{{0}}), "0");
        check(144, p144(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(145, p145(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "4");
        check(145, p145(new int[][]{{0}}), "0");
        check(145, p145(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(146, p146(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "1");
        check(146, p146(new int[][]{{0}}), "1");
        check(146, p146(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "2");
        check(147, p147(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "2");
        check(147, p147(new int[][]{{0}}), "0");
        check(147, p147(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "0");
        check(148, p148(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "0");
        check(148, p148(new int[][]{{0}}), "0");
        check(148, p148(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "2");
        check(149, p149(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "4");
        check(149, p149(new int[][]{{0}}), "1");
        check(149, p149(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "2");
        check(150, p150(new int[][]{{0,4,1,0},{4,0,2,1},{1,2,0,5},{0,1,5,0}}), "0");
        check(150, p150(new int[][]{{0}}), "0");
        check(150, p150(new int[][]{{0,2,0},{2,0,0},{0,0,0}}), "-1");
        check(151, p151(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "3");
        check(151, p151(new int[][]{{0}}), "0");
        check(151, p151(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(152, p152(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "3");
        check(152, p152(new int[][]{{0}}), "0");
        check(152, p152(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(153, p153(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "0");
        check(153, p153(new int[][]{{0}}), "0");
        check(153, p153(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(154, p154(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "0");
        check(154, p154(new int[][]{{0}}), "0");
        check(154, p154(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(155, p155(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "16");
        check(155, p155(new int[][]{{0}}), "0");
        check(155, p155(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "4");
        check(156, p156(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "8");
        check(156, p156(new int[][]{{0}}), "0");
        check(156, p156(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "4");
        check(157, p157(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "2");
        check(157, p157(new int[][]{{0}}), "0");
        check(157, p157(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(158, p158(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "0");
        check(158, p158(new int[][]{{0}}), "1");
        check(158, p158(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "2");
        check(159, p159(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "3");
        check(159, p159(new int[][]{{0}}), "0");
        check(159, p159(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "0");
        check(160, p160(new int[][]{{1,1,0},{0,1,0},{1,0,1}}), "1");
        check(160, p160(new int[][]{{0}}), "0");
        check(160, p160(new int[][]{{0,0,0},{0,1,0},{0,0,0}}), "1");
        check(160, p160(new int[][]{{1,1},{1,1}}), "4");
        check(161, p161(new int[]{1,2,3,5},5), "true");
        check(161, p161(new int[]{2},1), "false");
        check(162, p162(new int[]{1,2,3,5},5), "2");
        check(162, p162(new int[]{2},1), "0");
        check(163, p163(new int[]{1,2,3,5},5), "6");
        check(163, p163(new int[]{2},1), "0");
        check(164, p164(new int[]{1,2,3,5},5), "14");
        check(164, p164(new int[]{2},1), "0");
        check(165, p165(new int[]{1,2,3,5},5), "5");
        check(165, p165(new int[]{2},1), "0");
        check(166, p166(new int[]{1,2,3,5},5), "1");
        check(166, p166(new int[]{2},1), "-1");
        check(166, p166(new int[]{1,3,4},6), "2");
        check(167, p167(new int[]{1,2,3,5},5), "1");
        check(167, p167(new int[]{2},1), "-1");
        check(168, p168(new int[]{1,2,3,5},5), "2");
        check(168, p168(new int[]{2},1), "-1");
        check(169, p169(new int[]{1,2,3,5},5), "7");
        check(169, p169(new int[]{2},1), "2");
        check(170, p170(new int[]{1,2,3,5},5), "4");
        check(170, p170(new int[]{2},1), "1");
        check(170, p170(new int[]{10,9,2,5,3,7,101,18},1), "4");
        check(171, p171(3), "[123, 132, 213, 231, 312, 321]");
        check(171, p171(1), "[1]");
        check(172, p172(3), "[231, 312]");
        check(172, p172(1), "[]");
        check(173, p173(3), "[123, 213, 321]");
        check(173, p173(1), "[1]");
        check(174, p174(3), "[]");
        check(174, p174(1), "[1]");
        check(174, p174(4), "[2413, 3142]");
        check(175, p175(3), "[000, 001, 010, 100, 101]");
        check(175, p175(1), "[0, 1]");
        check(176, p176(3), "[001, 010, 100]");
        check(176, p176(1), "[0]");
        check(177, p177(3), "[101, 110, 111]");
        check(177, p177(1), "[1]");
        check(178, p178(3), "[001, 010, 011, 100, 101, 110]");
        check(178, p178(1), "[0, 1]");
        check(179, p179(3), "[((())), (()()), (())(), ()(()), ()()()]");
        check(179, p179(1), "[()]");
        check(180, p180(3), "[111, 12, 3]");
        check(180, p180(1), "[1]");
        check(181, p181(new int[]{4,1,3,2,5},2), "4");
        check(181, p181(new int[]{1},1), "1");
        check(182, p182(new int[]{4,1,3,2,5},2), "9");
        check(182, p182(new int[]{1},1), "1");
        check(183, p183(new int[]{4,1,3,2,5},2), "2");
        check(183, p183(new int[]{1},1), "1");
        check(184, p184(new int[]{4,1,3,2,5},2), "3");
        check(184, p184(new int[]{1},1), "1");
        check(185, p185(new int[]{4,1,3,2,5},2), "[4, 1, 3, 2, 3]");
        check(185, p185(new int[]{1},1), "[1]");
        check(186, p186(new int[]{4,1,3,2,5},2), "33");
        check(186, p186(new int[]{1},1), "0");
        check(187, p187(new int[]{4,1,3,2,5},2), "1");
        check(187, p187(new int[]{1},1), "1");
        check(188, p188(new int[]{4,1,3,2,5},2), "9");
        check(188, p188(new int[]{1},1), "1");
        check(189, p189(new int[]{4,1,3,2,5},2), "15");
        check(189, p189(new int[]{1},1), "1");
        check(189, p189(new int[]{1,-1,-2,4,-7,3},2), "7");
        check(190, p190(new int[]{4,1,3,2,5},2), "10");
        check(190, p190(new int[]{1},1), "1");
        check(191, p191(new int[]{1,1,2,3,1,2},2), "5");
        check(191, p191(new int[]{7},1), "1");
        check(191, p191(new int[]{1,2,1,3,2},2), "4");
        check(192, p192(new int[]{1,1,2,3,1,2},2), "4");
        check(192, p192(new int[]{7},1), "1");
        check(192, p192(new int[]{1,2,1,3,2},2), "4");
        check(193, p193(new int[]{1,1,2,3,1,2},2), "5");
        check(193, p193(new int[]{7},1), "1");
        check(193, p193(new int[]{1,2,1,3,2},2), "3");
        check(194, p194(new int[]{1,1,2,3,1,2},2), "[1, 2, 3, 1, 2]");
        check(194, p194(new int[]{7},1), "[7]");
        check(195, p195(new int[]{1,1,2,3,1,2},2), "5");
        check(195, p195(new int[]{7},1), "1");
        check(196, p196(new int[]{1,1,2,3,1,2},2), "[1, -1, 2, 2, 2, 3]");
        check(196, p196(new int[]{7},1), "[7]");
        check(197, p197(new int[]{4,2,0,3,0,0},2), "[4, 2, 3]");
        check(197, p197(new int[]{0},1), "[-1]");
        check(198, p198(new int[]{4,2,0,3,0,0},2), "[2, 3, 4]");
        check(198, p198(new int[]{0},1), "[-1]");
        check(199, p199(new int[]{4,2,0,3,0,0},2), "[2, 3, 4]");
        check(199, p199(new int[]{0},1), "[-1]");
        check(199, p199(new int[]{5,7,5,7,4,5,0,0,0,0},2), "[5, 7, 5, 4]");
        check(200, p200(new int[]{4,2,0,3,0,0},2), "[2, 4, 3]");
        check(200, p200(new int[]{0},1), "[-1]");
        System.out.println("All sample checks passed.");
        exhaustive();
    }
}
