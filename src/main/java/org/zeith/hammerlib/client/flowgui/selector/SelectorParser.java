package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.*;
import java.util.function.Predicate;

public class SelectorParser
{
	private static final Map<String, IFunctionParser> BUILT_IN_PARSERS = new HashMap<>();
	
	static
	{
		registerGlobalPseudoParser("has", DescendantSelector::parse);
		registerGlobalPseudoParser("first-child", p -> SelectorFilter.FIRST_CHILD);
		registerGlobalPseudoParser("last-child", c -> SelectorFilter.LAST_CHILD);
		registerGlobalPseudoParser("hover", c -> SelectorFilter.HOVER);
	}
	
	private final Map<String, IFunctionParser> parsers;
	
	private final String source;
	private int cursor;
	
	public SelectorParser(String source)
	{
		this.source = Objects.requireNonNull(source);
		this.parsers = new HashMap<>(BUILT_IN_PARSERS);
	}
	
	protected SelectorParser(String source, Map<String, IFunctionParser> parsers)
	{
		this.source = Objects.requireNonNull(source);
		this.parsers = new HashMap<>(parsers);
	}
	
	public void registerPseudoParser(String name, IFunctionParser parser)
	{
		parsers.put(name, parser);
	}
	
	public GuiSelector parse()
	{
		var variants = new ArrayList<ParsedSelector>();
		
		skipWhitespace();
		
		while(!isEnd())
		{
			variants.add(parseComplexSelector());
			
			skipWhitespace();
			
			if(isEnd())
				break;
			
			expect(',');
			skipWhitespace();
			
			if(isEnd())
				throw error("Expected selector after ','");
		}
		
		if(variants.isEmpty())
			throw error("Empty selector");
		
		return new GuiSelector(
				source,
				Collections.unmodifiableList(variants)
		);
	}
	
	private ParsedSelector parseComplexSelector()
	{
		var steps = new ArrayList<SelectorStep>();
		
		steps.add(parseCompoundSelector(' '));
		
		while(true)
		{
			boolean hadWhitespace = skipWhitespace();
			
			if(isEnd() || peek() == ',')
				break;
			
			char relation;
			
			if(peek() == '>')
			{
				cursor++;
				skipWhitespace();
				relation = '>';
			} else if(hadWhitespace)
			{
				relation = ' ';
			} else
			{
				throw error("Expected combinator or end of selector");
			}
			
			steps.add(parseCompoundSelector(relation));
		}
		
		return new ParsedSelector(
				Collections.unmodifiableList(steps)
		);
	}
	
	private SelectorStep parseCompoundSelector(char relation)
	{
		var ids = new HashSet<String>();
		var tags = new HashSet<String>();
		var extra = new ArrayList<Predicate<GuiObject>>();
		
		boolean hasSimpleSelector = false;
		
		while(!isEnd())
		{
			char c = peek();
			
			if(c == '#')
			{
				cursor++;
				ids.add(parseIdentifier());
				hasSimpleSelector = true;
			} else if(c == '.')
			{
				cursor++;
				tags.add(parseIdentifier());
				hasSimpleSelector = true;
			} else if(c == '*')
			{
				cursor++;
				hasSimpleSelector = true;
			} else if(c == ':')
			{
				cursor++;
				extra.add(parsePseudoSelector());
				hasSimpleSelector = true;
			} else
			{
				break;
			}
		}
		
		if(!hasSimpleSelector)
			throw error("Expected compound selector");
		
		return new SelectorStep(
				Collections.unmodifiableSet(ids),
				Collections.unmodifiableSet(tags),
				Collections.unmodifiableList(extra),
				relation
		);
	}
	
	public Predicate<GuiObject> parsePseudoSelector()
	{
		String name = parseIdentifier();
		
		IFunctionParser parser = parsers.get(name);
		if(parser == null)
			throw error("Unknown pseudo-selector parser: :" + name);
		
		return parser.parse(this);
	}
	
	public GuiSelector parseSelectorArgument()
	{
		int start = cursor;
		int depth = 0;
		
		while(!isEnd())
		{
			char c = peek();
			
			if(c == '(')
				depth++;
			else if(c == ')')
			{
				if(depth == 0)
					break;
				
				depth--;
			}
			
			cursor++;
		}
		
		String argument = source.substring(start, cursor).trim();
		
		if(argument.isEmpty())
			throw error("Empty pseudo-selector argument");
		
		return parseSelector(argument);
	}
	
	public String parseIdentifier()
	{
		int start = cursor;
		
		while(!isEnd())
		{
			char c = peek();
			
			if(isIdentifierCharacter(c))
				cursor++;
			else
				break;
		}
		
		if(start == cursor)
			throw error("Expected identifier");
		
		return source.substring(start, cursor);
	}
	
	public static boolean isIdentifierCharacter(char c)
	{
		return c >= 'a' && c <= 'z'
				|| c >= 'A' && c <= 'Z'
				|| c >= '0' && c <= '9'
				|| c == '_'
				|| c == '-';
	}
	
	public boolean skipWhitespace()
	{
		int start = cursor;
		
		while(!isEnd() && Character.isWhitespace(peek()))
			cursor++;
		
		return start != cursor;
	}
	
	public void expect(char expected)
	{
		if(isEnd() || peek() != expected)
			throw error("Expected '" + expected + "'");
		
		cursor++;
	}
	
	public char peek()
	{
		return source.charAt(cursor);
	}
	
	public boolean isEnd()
	{
		return cursor >= source.length();
	}
	
	public IllegalArgumentException error(String message)
	{
		return new IllegalArgumentException(
				message +
						" at position " + cursor +
						" in selector: " + source
		);
	}
	
	public void step(int i)
	{
		cursor += i;
	}
	
	public GuiSelector parseSelector(String selector)
	{
		return new SelectorParser(selector, parsers).parse();
	}
	
	public static void registerGlobalPseudoParser(String name, IFunctionParser parser)
	{
		BUILT_IN_PARSERS.put(name, parser);
	}
}