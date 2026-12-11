package com.example.stockflow;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Self-written algorithms used by the GUI. */
public final class Algorithms {
    private Algorithms() {}

    /** Sorts IDs like P999 before P1000 by the number part. */
    public static final Comparator<Product> BY_ID = Comparator.comparingInt(p -> idNumber(p.getId()));
    public static final Comparator<Product> BY_NAME = (a, b) -> a.getName().compareToIgnoreCase(b.getName());
    public static final Comparator<Product> BY_PRICE = Comparator.comparingDouble(Product::getPrice);
    public static final Comparator<Product> BY_STOCK = Comparator.comparingInt(Product::getStock);
    /** Lowest stock first, then by name. */
    public static final Comparator<Product> BY_STOCK_THEN_NAME = (a, b) -> {
        int c = Integer.compare(a.getStock(), b.getStock());
        return c != 0 ? c : a.getName().compareToIgnoreCase(b.getName());
    };

    // number part of the ID, bad IDs go last
    private static int idNumber(String id) {
        try { return Integer.parseInt(id.replaceAll("\\D", "")); } catch (NumberFormatException e) { return Integer.MAX_VALUE; }
    }

    /** Quick sort, average O(n log n). Returns a new list. */
    public static <T> List<T> quickSort(List<T> input, Comparator<? super T> cmp) {
        List<T> a = new ArrayList<>(input);
        quickSort(a, 0, a.size() - 1, cmp);
        return a;
    }

    private static <T> void quickSort(List<T> a, int lo, int hi, Comparator<? super T> cmp) {
        while (lo < hi) {
            int p = partition(a, lo, hi, cmp);
            // do the smaller side first
            if (p - lo < hi - p) { quickSort(a, lo, p - 1, cmp); lo = p + 1; }
            else { quickSort(a, p + 1, hi, cmp); hi = p - 1; }
        }
    }

    private static <T> int partition(List<T> a, int lo, int hi, Comparator<? super T> cmp) {
        // middle item as pivot
        swap(a, (lo + hi) >>> 1, hi);
        T pivot = a.get(hi);
        int i = lo;
        // smaller items go to the left
        for (int j = lo; j < hi; j++)
            if (cmp.compare(a.get(j), pivot) < 0) swap(a, i++, j);
        swap(a, i, hi);
        return i;
    }

    /** Swaps two positions in a list. */
    private static <T> void swap(List<T> a, int i, int j) {
        T temp = a.get(i);
        a.set(i, a.get(j));
        a.set(j, temp);
    }

    /** Binary search by product ID, O(log n). List must be sorted by ID. Returns the index or -1. */
    public static int binarySearchById(List<Product> sortedById, String id) {
        // compare by number, not text
        int target = idNumber(id), lo = 0, hi = sortedById.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cur = idNumber(sortedById.get(mid).getId());
            if (cur == target) return mid;
            if (cur < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    /** Up to this size uses Insertion Sort. Larger uses Quick Sort. */
    public static final int INSERTION_LIMIT = 20;

    /** Insertion sort, O(n^2) worst case, O(n) when nearly sorted. Returns a new list. */
    public static <T> List<T> insertionSort(List<T> input, Comparator<? super T> cmp) {
        List<T> a = new ArrayList<>(input);
        for (int i = 1; i < a.size(); i++) {
            T key = a.get(i);
            int j = i - 1;
            // shift bigger items to the right
            while (j >= 0 && cmp.compare(a.get(j), key) > 0) {
                a.set(j + 1, a.get(j));
                j--;
            }
            a.set(j + 1, key);
        }
        return a;
    }

    /** Insertion Sort for small lists, Quick Sort for larger ones. */
    public static <T> List<T> sort(List<T> input, Comparator<? super T> cmp) {
        // small list uses insertion, big list uses quick
        return input.size() <= INSERTION_LIMIT ? insertionSort(input, cmp) : quickSort(input, cmp);
    }

    /** Binary search by name, O(log n). List must be sorted by name. Returns the index or -1. */
    public static int binarySearchByName(List<Product> sortedByName, String name) {
        String target = name.trim();
        int lo = 0, hi = sortedByName.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = sortedByName.get(mid).getName().compareToIgnoreCase(target);
            if (c == 0) return mid;
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    /** Edit distance (insert, delete, replace). Time O(m*n), space O(n) because only two rows are kept. */
    public static int levenshtein(String a, String b) {
        // two rows only to save memory
        int[] prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                // 0 if same letter, 1 if different
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                // cheapest of insert, delete, replace
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            // swap rows
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[b.length()];
    }

    /** True if the text or any word in it is close to the query. */
    public static boolean fuzzyContains(String text, String query) {
        String t = text.toLowerCase(Locale.ROOT), q = query.toLowerCase(Locale.ROOT).trim();
        // empty or exact match counts as a hit
        if (q.isEmpty() || t.contains(q)) return true;
        // longer query allows more typos
        int allowed = q.length() <= 3 ? 0 : q.length() <= 6 ? 1 : 2;
        if (allowed == 0) return false;
        // check each word
        for (String word : t.split("[^a-z0-9]+"))
            if (!word.isEmpty() && levenshtein(word, q) <= allowed) return true;
        return false;
    }
}
 