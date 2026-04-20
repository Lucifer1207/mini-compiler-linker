package compiler;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    Map<String, String> table = new HashMap<>();
    private int addressCounter = 100;

    public void add(String name) {
        if (!table.containsKey(name)) {
            table.put(name, "MEM" + addressCounter);
            addressCounter += 4;
        }
    }

    public String get(String name) {
        return table.get(name);
    }

    public void print() {
        System.out.println("\nSymbol Table:");
        for (String key : table.keySet()) {
            System.out.println(key + " -> " + table.get(key));
        }
    }
}