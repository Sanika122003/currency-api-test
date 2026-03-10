import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.ArrayList;
import java.util.Map;

public class CurrencyApiTest {

    @Test
    public void testCurrencies() {


        String baseUrl = "https://latest.currency-api.pages.dev/v1";

        Response response = RestAssured.get(baseUrl + "/currencies.json");

        Assert.assertEquals(response.getStatusCode(), 200);

        Map<String, String> currencies = response.jsonPath().getMap("$");

        Assert.assertTrue(currencies.size() > 20);
        Assert.assertTrue(currencies.containsKey("usd"));
        Assert.assertTrue(currencies.containsKey("gbp"));

        ArrayList<String> currencyList = new ArrayList<>(currencies.keySet());

        int expectedPairs = 0;
        boolean firstIteration = true;

        for (String currency : currencyList) {

            String url = baseUrl + "/currencies/" + currency + ".json";

            Response res = RestAssured.get(url);

            if (res.getStatusCode() != 200) {
                System.out.println("Skipping currency: " + currency);
                continue;
            }
            Map<String, Object> data = res.jsonPath().getMap(currency);

            int pairCount = data.size();

            System.out.println(currency + " -> pairs: " + pairCount);

            if (firstIteration) {
                expectedPairs = pairCount;
                firstIteration = false;
            } else {
                Assert.assertEquals(pairCount, expectedPairs);
            }
        }
    }
}