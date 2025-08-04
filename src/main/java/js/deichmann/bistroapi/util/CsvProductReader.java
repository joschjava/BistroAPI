package js.deichmann.bistroapi.util;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.model.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class CsvProductReader {

    public List<Product> readProductsFromFile(File csvFile) {
        List<Product> products = new ArrayList<>();
        try (FileReader fileReader = new FileReader(csvFile)) {
            CSVReader csvReader = new CSVReader(fileReader);
            csvReader.skip(1); // Skip description header

            String[] line;
            while ((line = csvReader.readNext()) != null) {
                try {
                    long id = Long.parseLong(line[0].trim());
                    String name = line[1].trim();
                    BigDecimal price = new BigDecimal(line[2].trim());
                    ProductCategory category = ProductCategory.fromInt(Integer.parseInt(line[3].trim()));
                    products.add(new Product(id, name, price, category));
                } catch (NumberFormatException e) {
                    log.warn("Skipping invalid CSV line: {}", String.join(",", line));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read CSV file:" + csvFile.getAbsolutePath());
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
        return products;
    }

}
