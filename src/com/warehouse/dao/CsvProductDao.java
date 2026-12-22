package com.warehouse.dao;

import com.warehouse.criteria.SearchCriteria;
import com.warehouse.entity.Product;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads products from text files in a data directory, one file per category.
 * <p>
 * The first line of every file is a header and is skipped. Empty lines and lines that start
 * with {@code #} are skipped too. A damaged line does not stop the search: it is skipped and
 * reported to the log.
 */
public class CsvProductDao implements ProductDao {

    private static final Logger LOG = Logger.getLogger(CsvProductDao.class.getName());
    private static final String COMMENT_PREFIX = "#";

    private final Path dataDir;
    private final List<ProductSource> sources;

    /**
     * @param dataDir directory that contains the data files
     * @param sources one entry for every data file to read
     */
    public CsvProductDao(Path dataDir, List<ProductSource> sources) {
        if (dataDir == null || sources == null || sources.isEmpty()) {
            throw new IllegalArgumentException("Data directory and at least one source are required");
        }
        this.dataDir = dataDir;
        this.sources = List.copyOf(sources);
    }

    @Override
    public List<Product> find(SearchCriteria criteria) throws DaoException {
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria must not be null");
        }
        List<Product> found = new ArrayList<>();
        for (ProductSource source : sources) {
            for (Product product : readAll(source)) {
                if (criteria.matches(product)) {
                    found.add(product);
                }
            }
        }
        return found;
    }

    private List<Product> readAll(ProductSource source) throws DaoException {
        Path file = dataDir.resolve(source.getFileName());
        if (!Files.isRegularFile(file)) {
            throw new DaoException("Data file not found: " + file);
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DaoException("Cannot read data file " + file + ": " + e.getMessage(), e);
        }

        List<Product> products = new ArrayList<>();
        // index 0 is the header line
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith(COMMENT_PREFIX)) {
                continue;
            }
            try {
                products.add(source.parse(line));
            } catch (IllegalArgumentException e) {
                LOG.log(Level.WARNING, "Skipped line {0} of {1}: {2}",
                        new Object[]{i + 1, file.getFileName(), e.getMessage()});
            }
        }
        return products;
    }
}
