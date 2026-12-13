package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import si.fri.macrocounter.domain.ShoppingListMatcher.Label;
import si.fri.macrocounter.domain.ShoppingListMatcher.ListLine;
import si.fri.macrocounter.domain.ShoppingListMatcher.MatchedLine;
import si.fri.macrocounter.domain.ShoppingListMatcher.OfferLine;
import si.fri.macrocounter.domain.ShoppingListMatcher.Result;

public class ShoppingListMatcherTest {

    private static final String JOGURT = "3838847012347";
    private static final String MLEKO = "3831002003105";
    private static final String KOSMICI = "3835001234560";

    @Test
    public void primerIzSpecifikacije() {
        List<ListLine> list = Arrays.asList(
                new ListLine(JOGURT, "Jogurt navadni 3,2 %", 4),
                new ListLine(MLEKO, "Mleko", 1),
                new ListLine(KOSMICI, "Ovseni kosmiči", 1));
        List<OfferLine> offers = Arrays.asList(
                new OfferLine("p1", JOGURT, "Jogurt navadni 3,2 %", 89, 10, true),
                new OfferLine("p2", KOSMICI, "Ovseni kosmiči", 249, 3, true));

        Result result = ShoppingListMatcher.match(list, offers);

        assertEquals(605, result.getTotalCent());
        MatchedLine jogurt = result.getLines().get(0);
        assertEquals(4, jogurt.getOrderedPieces());
        assertEquals(Label.IN_OFFER, jogurt.getLabel());
        assertEquals(356, jogurt.getLineTotalCent());
        MatchedLine mleko = result.getLines().get(1);
        assertEquals(Label.NOT_IN_OFFER, mleko.getLabel());
        assertNull(mleko.getOffer());
        assertEquals(0, mleko.getOrderedPieces());
        MatchedLine kosmici = result.getLines().get(2);
        assertEquals(1, kosmici.getOrderedPieces());
        assertEquals(249, kosmici.getLineTotalCent());
        assertEquals(2, result.getOrderedLines().size());
        assertTrue(result.hasOrderedLines());
    }

    @Test
    public void zalogaManjsaOdKolicine() {
        Result result = ShoppingListMatcher.match(
                Collections.singletonList(new ListLine(JOGURT, "Jogurt", 4)),
                Collections.singletonList(new OfferLine("p1", JOGURT, "Jogurt", 89, 3, true)));
        MatchedLine line = result.getLines().get(0);
        assertEquals(3, line.getOrderedPieces());
        assertEquals(Label.ONLY_AVAILABLE, line.getLabel());
        assertEquals(3, line.getAvailable());
        assertEquals(267, result.getTotalCent());
    }

    @Test
    public void zalogaNicJeNiVPonudbi() {
        Result result = ShoppingListMatcher.match(
                Collections.singletonList(new ListLine(JOGURT, "Jogurt", 4)),
                Collections.singletonList(new OfferLine("p1", JOGURT, "Jogurt", 89, 0, true)));
        assertEquals(Label.NOT_IN_OFFER, result.getLines().get(0).getLabel());
        assertEquals(0, result.getTotalCent());
        assertFalse(result.hasOrderedLines());
    }

    @Test
    public void neaktivnaPonudbaSeNeUjame() {
        Result result = ShoppingListMatcher.match(
                Collections.singletonList(new ListLine(JOGURT, "Jogurt", 1)),
                Collections.singletonList(new OfferLine("p1", JOGURT, "Jogurt", 89, 10, false)));
        assertEquals(Label.NOT_IN_OFFER, result.getLines().get(0).getLabel());
        assertFalse(result.hasOrderedLines());
    }

    @Test
    public void nobenaPostavkaNiVPonudbi() {
        Result result = ShoppingListMatcher.match(
                Collections.singletonList(new ListLine(MLEKO, "Mleko", 1)),
                Collections.<OfferLine>emptyList());
        assertFalse(result.hasOrderedLines());
        assertEquals(0, result.getTotalCent());
    }
}
