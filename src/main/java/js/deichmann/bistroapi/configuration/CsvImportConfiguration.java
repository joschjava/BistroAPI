package js.deichmann.bistroapi.configuration;


import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.service.ProductService;
import js.deichmann.bistroapi.util.CsvProductReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.*;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.FileReadingMessageSource;
import org.springframework.integration.file.filters.AcceptOnceFileListFilter;
import org.springframework.integration.file.filters.CompositeFileListFilter;
import org.springframework.integration.file.filters.SimplePatternFileListFilter;
import org.springframework.messaging.MessageChannel;

import java.io.File;
import java.util.List;

@Configuration
@IntegrationComponentScan
@RequiredArgsConstructor
@Slf4j
public class CsvImportConfiguration {

    private final ProductService productService;

    @Value("${app.csv.file-path}")
    private String filePath;

    @Value("${app.csv.file-name}")
    private String filename;

    private final CsvProductReader csvProductReader;

    @Bean
    public MessageChannel csvFileChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel productsChannel() {
        return new DirectChannel();
    }

    @Bean
    @InboundChannelAdapter(value = "csvFileChannel", poller = @Poller(fixedDelay = "10000"))
    MessageSource<File> fileReadingMessageSource() {
        FileReadingMessageSource sourceReader = new FileReadingMessageSource();
        CompositeFileListFilter<File> filters = new CompositeFileListFilter<>();
        filters.addFilter(new SimplePatternFileListFilter(filename));
        filters.addFilter(new AcceptOnceFileListFilter<>());
        sourceReader.setDirectory(new File(filePath));
        sourceReader.setFilter(filters);
        return sourceReader;
    }

    @Transformer(inputChannel = "csvFileChannel", outputChannel = "productsChannel")
    public List<Product> csvConverter(File csvFile) {
        return csvProductReader.readProductsFromFile(csvFile);
    }

    @ServiceActivator(inputChannel = "productsChannel")
    public void process(List<Product> products) {
        productService.bulkCreateProducts(products);
    }

}
