package Parser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;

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
			throw new IllegalStateException("Cannot exit global scope");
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
		throw new IllegalStateException();
	}

	Symbol declare(String name, Type type) {
		Symbol symbol = new Symbol(name, type, pointer);
		if (isDeclaredLocally(name)) throw new IllegalStateException();
		allSymbols.add(symbol);
		HashMap<String, Symbol> scope = getCurrent();
		scope.put(name, symbol);
		return symbol;
	}
}
