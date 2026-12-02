package spreadsheet.formula;

import java.util.List;
import java.util.Set;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;

public interface Argument {

    List<Double> values(Spreadsheet spreadsheet);

    Set<Coordinate> references();
    
}
