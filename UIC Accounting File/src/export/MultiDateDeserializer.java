package export;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

public class MultiDateDeserializer extends StdDeserializer<Date> {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final List<String> PATTERNS = List.of(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",   // 2023-02-10T11:01:48.123+0000
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", // 2023-02-10T11:01:48.123+00:00 or Z
            "yyyy-MM-dd'T'HH:mm:ssZ",       // 2023-02-10T11:01:48+0000  <-- Matches your string
            "yyyy-MM-dd'T'HH:mm:ssXXX",     // 2023-02-10T11:01:48+00:00 or Z
            "yyyy-MM-dd'T'HH:mm:ss",        // 2023-02-10T11:01:48
            "yyyy-MM-dd"                    // 2023-02-10
    );

    public MultiDateDeserializer() {
        this(null);
    }

    public MultiDateDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
        String dateStr = p.getText().trim();
        for (String pattern : PATTERNS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern);
                sdf.setLenient(false); // Prevents invalid dates like Feb 30 from rolling over
                return sdf.parse(dateStr);
            } catch (ParseException ignored) {
            }
        }
        throw new IOException("Unparseable date: \"" + dateStr + "\"");
    }


}