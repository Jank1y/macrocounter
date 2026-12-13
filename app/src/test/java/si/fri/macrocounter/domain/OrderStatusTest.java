package si.fri.macrocounter.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class OrderStatusTest {

    private static final DeliveryMethod PREVZEM = DeliveryMethod.PREVZEM;
    private static final DeliveryMethod DOSTAVA = DeliveryMethod.DOSTAVA;

    @Test
    public void novoVPotrjenoAliZavrnjeno() {
        assertEquals(Arrays.asList(OrderStatus.POTRJENO, OrderStatus.ZAVRNJENO),
                OrderStatus.NOVO.merchantTargets(PREVZEM));
        assertTrue(OrderStatus.NOVO.canMerchantChangeTo(OrderStatus.POTRJENO, PREVZEM));
        assertTrue(OrderStatus.NOVO.canMerchantChangeTo(OrderStatus.ZAVRNJENO, DOSTAVA));
    }

    @Test
    public void potrjenoVPripravljeno() {
        assertTrue(OrderStatus.POTRJENO.canMerchantChangeTo(OrderStatus.PRIPRAVLJENO, PREVZEM));
        assertFalse(OrderStatus.POTRJENO.canMerchantChangeTo(OrderStatus.PREVZETO, PREVZEM));
    }

    @Test
    public void pripravljenoGledeNaNacin() {
        assertTrue(OrderStatus.PRIPRAVLJENO.canMerchantChangeTo(OrderStatus.PREVZETO, PREVZEM));
        assertFalse(OrderStatus.PRIPRAVLJENO.canMerchantChangeTo(OrderStatus.DOSTAVLJENO, PREVZEM));
        assertTrue(OrderStatus.PRIPRAVLJENO.canMerchantChangeTo(OrderStatus.DOSTAVLJENO, DOSTAVA));
        assertFalse(OrderStatus.PRIPRAVLJENO.canMerchantChangeTo(OrderStatus.PREVZETO, DOSTAVA));
    }

    @Test
    public void preskokiNisoDovoljeni() {
        assertFalse(OrderStatus.NOVO.canMerchantChangeTo(OrderStatus.PRIPRAVLJENO, PREVZEM));
        assertFalse(OrderStatus.NOVO.canMerchantChangeTo(OrderStatus.PREVZETO, PREVZEM));
        assertFalse(OrderStatus.NOVO.canMerchantChangeTo(OrderStatus.DOSTAVLJENO, DOSTAVA));
        assertFalse(OrderStatus.POTRJENO.canMerchantChangeTo(OrderStatus.DOSTAVLJENO, DOSTAVA));
    }

    @Test
    public void koncniStatusiNimajoPrehodov() {
        for (OrderStatus s : Arrays.asList(OrderStatus.PREVZETO, OrderStatus.DOSTAVLJENO,
                OrderStatus.ZAVRNJENO, OrderStatus.PREKLICANO)) {
            assertTrue(s.merchantTargets(PREVZEM).isEmpty());
            assertTrue(s.merchantTargets(DOSTAVA).isEmpty());
        }
    }

    @Test
    public void kode() {
        assertEquals(OrderStatus.NOVO, OrderStatus.fromCode("novo"));
        assertEquals("dostavljeno", OrderStatus.DOSTAVLJENO.getCode());
    }
}
