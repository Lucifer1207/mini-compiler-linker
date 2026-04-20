package compiler;

import java.util.ArrayList;
import java.util.List;

public class Linker {

    private SymbolTable symbolTable;

    public Linker(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public List<String> link(List<String> instructions) {
        List<String> resolved = new ArrayList<>();

        for (String instr : instructions) {

            for (String symbol : symbolTableKeys()) {
                if (instr.contains(symbol)) {
                    instr = instr.replace(symbol, symbolTable.get(symbol));
                }
            }

            resolved.add(instr);
        }

        return resolved;
    }

    private List<String> symbolTableKeys() {
        return new ArrayList<>(symbolTable.table.keySet());
    }
}