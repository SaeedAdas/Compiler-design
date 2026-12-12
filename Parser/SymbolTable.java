package Parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class SymbolTable {
	
	ArrayList<HashMap<String, Symbol>> scopes;
	ArrayList<Symbol> allSymbols;
	int pointer;

	SymbolTable() {
		scopes = new ArrayList<>();
		allSymbols = new ArrayList<>();
		pointer = -1;
		enterScope();
	}

	void enterScope() {
		pointer++;
		scopes.add(new HashMap<>());
	}

	void exitScope() {
		if (pointer <= 0) {
			throw new SemanticException("Cannot exit global scope");
		}

		scopes.remove(pointer);
		pointer--;
	}

	int scopeDepth() {
		return pointer;
	}

	HashMap<String, Symbol> getCurrent() {
		return scopes.get(pointer);
	}

	boolean isDeclaredLocally(String name) {
		return getCurrent().containsKey(name);
	}

	Symbol resolve(String name) {
		//int size = scopes.size();
		for (int i = pointer; i >= 0; i--) {
			HashMap<String, Symbol> currentScope = scopes.get(i);
			if (currentScope.containsKey(name)) {
				return currentScope.get(name);
			}
		}
		throw new SemanticException("Couldn't resolve " + name);
	}

	Symbol declare(String name, Type type) {
		Symbol symbol = new Symbol(name, type, pointer);
		if (isDeclaredLocally(name)) throw new SemanticException("Variable " + name + " was already declared locally");
		allSymbols.add(symbol);
		HashMap<String, Symbol> scope = getCurrent();
		scope.put(name, symbol);
		return symbol;
	}

	void dump() {

    System.out.println("\n=== SYMBOL TABLE ===");

    System.out.printf(
        Locale.ROOT,
        "%-5s %-15s %-12s %-12s%n",
        "ID", "Name", "Type", "Scope Depth"
    );

    for (Symbol symbol : allSymbols) {
			System.out.printf(
				Locale.ROOT,
				"%-5d %-15s %-12s %-12d%n",
				symbol.id,
				symbol.name,
				symbol.type,
				symbol.scopeDepth
			);
    	}
	}
}

