package authsys.core.sys;

/**
 * Does tokenizes the input string
 *
 * @author Tommy Gigler
 * @version 1
 */
public class Lexer extends java.lang.Object
{
  
  /**
   * is
   */  
  private String line;
  /**
   * is
   */  
  private String token;
  /**
   * is
   */  
  private int myIndex;
  
  
  /** Creates new Parser */
  public Lexer()
  {
  }
  
  /**
   * Returns a token that was lexed
   * @throws Exception at
   * @return a token that has been lexed from the textArea
   */  
  public String getToken() throws Exception
  {
    String hold = token;
    token = getNextToken().toLowerCase();
    return hold;
  }
  
  /**
   * Looks to see what the next token will be.
   * @return A copy of the next token
   */  
  public String peek()
  {
    return token;
  }
  
  /**
   * Counts the number of lines in the pseudocode
   * @param inputText the string to be counted for number of lines
   * @return a count of the number of lines
   */  
  public int countLines(java.lang.String inputText)
  {
    int count = 0;
    int index = -1;
    do
    {
      index = inputText.indexOf('\n', index + 1);
      ++count;
    } while(index != -1);
    return count;
  }
  
  /**
   * Does
   * @param inputText is
   * @return a
   */  
  public String[] getLines(java.lang.String inputText)
  {
    int numberOfLines = countLines(inputText);
    String lines[] = new String[numberOfLines];
    int begin = 0;
    int end = 0;
    for(int count = 0 ; count < numberOfLines ; count++)
    {
      end = inputText.indexOf('\n', begin);
      String s;
      if(end != -1) s = new String(inputText.substring(begin, end));
      else s = new String(inputText.substring(begin));
      lines[count] = s;
      begin = end + 1;
    }
    return lines;
  }
  
  /**
   * Does
   * @param aLine is a
   * @throws Exception at
   */  
  public void init(String aLine) throws Exception
  {
    line = aLine;
    myIndex = 0;
    token = getNextToken().toLowerCase();
  }
  
  /**
   * Does
   * @throws Exception at
   * @return a
   */  
  private String getNextToken() throws Exception
  {
    String returnString = "";
    while(myIndex < line.length() && (line.charAt(myIndex) == ' ' || line.charAt(myIndex) == '\t')) ++myIndex;
    if(line.length() <= myIndex) return returnString;
    int begin = myIndex;
    if(line.charAt(myIndex) == '*'
    || line.charAt(myIndex) == '+' || line.charAt(myIndex) == '-'
    || line.charAt(myIndex) == '(' || line.charAt(myIndex) == ')'
    || line.charAt(myIndex) == '[' || line.charAt(myIndex) == ']'
    || line.charAt(myIndex) == ',' || line.charAt(myIndex) == '.'
    || line.charAt(myIndex) == '%' || line.charAt(myIndex) == '\n')
      return line.substring(begin, ++myIndex);
    if(line.charAt(myIndex) == '&'){
      if(++myIndex < line.length() && line.charAt(myIndex) == '&')
        ++myIndex;
      return line.substring(begin, myIndex);
    }
    if(line.charAt(myIndex) == '/'){
      if(++myIndex < line.length() && line.charAt(myIndex) == '/')
        ++myIndex;
      return line.substring(begin, myIndex);
    }
    if(line.charAt(myIndex) == '|'){
      if(++myIndex < line.length() && line.charAt(myIndex) == '|')
        ++myIndex;
      return line.substring(begin, myIndex);
    }
    
    if(line.charAt(myIndex) == '<' || line.charAt(myIndex) == '>'
    || line.charAt(myIndex) == '=' || line.charAt(myIndex) == '!')
    {
      if(++myIndex < line.length() && line.charAt(myIndex) == '=')
        return line.substring(begin, ++myIndex);
      else return line.substring(begin, myIndex);
    }
    
    if(line.charAt(myIndex) == '"')
    {
      returnString += line.charAt(myIndex);
      while(line.charAt(++myIndex) != '"')
        returnString += line.charAt(myIndex);
      returnString += line.charAt(myIndex);
      ++myIndex;
      return returnString;   
    }
    
    if(line.charAt(myIndex) > 47 && line.charAt(myIndex) < 58)
    {
      while(myIndex < line.length() && (line.charAt(myIndex) > 64 && line.charAt(myIndex) < 91
      || line.charAt(myIndex) > 96 && line.charAt(myIndex) < 123
      || line.charAt(myIndex) > 47 && line.charAt(myIndex) < 58
      || line.charAt(myIndex) == 46))
        returnString += line.charAt(myIndex++);
      return returnString;
    }
    
    if(myIndex < line.length() && (line.charAt(myIndex) > 64 && line.charAt(myIndex) < 91
      || line.charAt(myIndex) > 96 && line.charAt(myIndex) < 123
      || line.charAt(myIndex) > 47 && line.charAt(myIndex) < 58)) {
      while(myIndex < line.length() && (line.charAt(myIndex) > 64 && line.charAt(myIndex) < 91
      || line.charAt(myIndex) > 96 && line.charAt(myIndex) < 123
      || line.charAt(myIndex) > 47 && line.charAt(myIndex) < 58))
        returnString += line.charAt(myIndex++);
      return returnString;
    }
    
    throw new Exception("Unrecognized Symbol");
  }
}





