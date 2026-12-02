package Parser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.FileReader;
import java.util.HashMap;
import java.util.ArrayList;

public class Symbol {
	String name;
	Type type;
	int scopeDepth;

	Symbol(String name, Type type, int scopeDepth) {
		this.name = name;
		this.type = type;
		this.scopeDepth = scopeDepth;
	}

	int getScopeDepth() {
		return scopeDepth;
	}

	@Override
	public String toString() {
		return "name: " + name + ", type: " + type;
	}
}
