package info.freelibrary.jpv3;

import static info.freelibrary.iiif.presentation.v3.properties.selectors.MediaFragmentSelector.MEDIA_FRAGMENT_SPECIFICATION_URI;
import static info.freelibrary.iiif.presentation.v3.utils.JsonKeys.BODY;
import static info.freelibrary.iiif.presentation.v3.utils.JsonKeys.CONTEXT;
import static info.freelibrary.iiif.presentation.v3.utils.JsonKeys.LANGUAGE;
import static info.freelibrary.iiif.presentation.v3.utils.JsonKeys.MOTIVATION;
import static java.nio.charset.StandardCharsets.UTF_8;

import info.freelibrary.iiif.presentation.v3.properties.selectors.FragmentSelector;
import info.freelibrary.iiif.presentation.v3.utils.JsonKeys;
import info.freelibrary.json.Json;
import info.freelibrary.json.JsonObject;
import info.freelibrary.json.JsonOptions;
import info.freelibrary.json.JsonValue;
import info.freelibrary.util.StringUtils;
import org.junit.Assert;
import org.junit.rules.TestName;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.Collections;
import java.util.List;

/**
 * Utilities for running tests. These were copied from jiiify-presentation's test utilities.
 */
public final class TestUtils {

    /** A file into which to write out any error diffs. */
    public static final Path DIFF_LINKS = Path.of("target/fixtures-diffs.html");

    /** The directory containing multipart CSV test fixtures. */
    public static final Path MULTIPART_CSV_DIR = Path.of("src/test/resources/csv/multi-part");

    /** A regex to replace the ID with a placeholder. */
    private static final String REPLACED_ID =
            "\"(https://(?:test\\.ingest\\.)?iiif\\.library\\.ucla\\.edu(?:/iiif/2)?/[^\"]*)\"";

    /** A placeholder ID. */
    private static final String REPLACE_ID = "\"PLACEHOLDER_ID\"";

    /** The JSON properties that are okay to collapse. */
    private static final List<String> COLLAPSIBLES = Arrays.asList(CONTEXT, BODY, MOTIVATION, LANGUAGE);

    /**
     * Creates a new private test utilities class.
     */
    private TestUtils() {
        // This is intentionally left empty.
    }

    /**
     * Swaps out an unpredictable ID pattern with a predictable placeholder.
     *
     * @param aJsonDoc The JSON document containing IDs to replace
     * @return The ID with replacement applied
     */
    public static String replaceIDs(final String aJsonDoc) {
        return aJsonDoc.replaceAll(REPLACED_ID, REPLACE_ID);
    }

    /**
     * Checks whether a path is one of the smaller multipart CSV fixtures.
     *
     * @param aPath A multipart fixture path
     * @return True if the path is a CSV fixture used by the smaller multipart tests
     */
    public static boolean isSmallMultipartCsv(final Path aPath) {
        final String name = aPath.getFileName().toString();

        return name.endsWith(".csv") && (name.startsWith("accion-") || name.startsWith("lat-"));
    }

    /**
     * Tests equality of two JSON strings.
     *
     * @param aName The name of the test being executed
     * @param anExpectedResult An expected JSON result
     * @param anActualResult An actual JSON result
     * @throws AssertionError If the two JSON strings are not equal
     * @throws RuntimeException If the fixtures' diff file could not be written
     */
    public static void assertEquals(final TestName aName, final String anExpectedResult, final String anActualResult) {
        final JsonOptions config = new JsonOptions().ignoreOrder(true).setCollapsibleArrays(COLLAPSIBLES).format(true);
        final JsonValue expected = Json.parse(anExpectedResult);
        final JsonValue actual = Json.parse(anActualResult);

        addConformsToIfNeeded(expected); // The library adds these by default, when appropriate

        // This double equality check can be problematic, since the first equals() is looser than the assertEquals --
        // `equals` will normalize duration floats, but `assertEquals` will not; so, the wrong error may be displayed
        if (!expected.equals(actual, config)) {
            try {
                Assert.assertEquals(expected.toString(config), actual.toString(config));
            } catch (final AssertionError details) {
                final Encoder encoder = Base64.getEncoder();
                final String diffLink = StringUtils.format(
                        "<p><a href=\"https://jsondiff.com/#left=data:base64,{}&right=data:base64,{}\">{}</a></p>",
                        new String(encoder.encode(expected.toString(config).getBytes()), UTF_8),
                        new String(encoder.encode(actual.toString(config).getBytes()), UTF_8), aName.getMethodName());

                try {
                    // Write a file of HTML links pointing to a better diffs display than what JUnit outputs
                    // We don't append, so this is really only useful when we're running a single test
                    Files.write(DIFF_LINKS, Collections.singletonList(diffLink), StandardOpenOption.CREATE,
                            StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (final IOException ioErrDetails) {
                    throw new RuntimeException(ioErrDetails);
                }

                throw new AssertionError(details.getMessage());
            }
        }
    }

    /**
     * Adds the conformsTo property to a JSON object if it doesn't already exist.
     *
     * @param aJsonValue The JSON to add the conformsTo property to
     */
    private static void addConformsToIfNeeded(final JsonValue aJsonValue) {
        if (!aJsonValue.isObject()) {
            return;
        }

        aJsonValue.asObject().getJsonArray(JsonKeys.ITEMS).ifPresent(items -> items.forEach(TestUtils::processItem));
    }

    /**
     * Processes a JSON item, looking for annotations.
     *
     * @param aItem An item to check for the presence of an annotation
     */
    private static void processItem(final JsonValue aItem) {
        aItem.asObject().getJsonArray(JsonKeys.ANNOTATIONS)
                .ifPresent(annotations -> annotations.forEach(TestUtils::processAnnotation));
    }

    /**
     * Processes an annotation, looking for annotation items.
     *
     * @param aAnnotation An annotation to check for the presence of an annotation item
     */
    private static void processAnnotation(final JsonValue aAnnotation) {
        aAnnotation.asObject().getJsonArray(JsonKeys.ITEMS)
                .ifPresent(items -> items.forEach(TestUtils::processAnnotationItem));
    }

    /**
     * Processes an annotation item, looking for a fragment selector.
     *
     * @param aAnnotationItem An annotation item to check for the presence of a fragment selector
     */
    private static void processAnnotationItem(final JsonValue aAnnotationItem) {
        if (!aAnnotationItem.isObject()) {
            return;
        }

        aAnnotationItem.asObject().get(JsonKeys.TARGET).filter(JsonValue::isObject).map(JsonValue::asObject)
                .flatMap(target -> target.getJsonObject(JsonKeys.SELECTOR)).filter(TestUtils::isFragmentSelector)
                .ifPresent(selector -> selector.set(JsonKeys.CONFORMS_TO, MEDIA_FRAGMENT_SPECIFICATION_URI.toString()));
    }

    /**
     * Checks if a selector is a fragment selector.
     *
     * @param aSelector A selector to check
     * @return True if the selector is a fragment selector, false otherwise
     */
    private static boolean isFragmentSelector(final JsonObject aSelector) {
        return aSelector.getString(JsonKeys.TYPE).filter(FragmentSelector.class.getSimpleName()::equals).isPresent();
    }
}
