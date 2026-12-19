package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    /* ------------------------------------------------------------------
     * Спецификациас бичсэн тестүүд (test-design.md — Хэсэг 1, төлөвлөгөө T1-T26).
     * Хүлээгдэх утгыг зөвхөн Javadoc-аас тооцсон: суурь -> +20% (weekend)
     * -> groupSize >= 10 бол дараагийн үнээс -15% -> int.
     * ------------------------------------------------------------------ */

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    @DisplayName("BVA: нас ангиудын ЗААГ (0/5, 6/17, 18/64, 65/120)")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age), "нас=" + age);
    }

    @ParameterizedTest(name = "basePrice({0}) -> IAE")
    @ValueSource(ints = {-1, 121})
    @DisplayName("BVA: хүчингүй нас (-1, 121) exception")
    void basePriceOutsideRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age), "нас=" + age);
    }

    @ParameterizedTest(name = "basePrice({0}) = {1} (ангийн дунд)")
    @CsvSource({
        "3, 0",
        "12, 5000",
        "30, 10000",
        "70, 4000"
    })
    @DisplayName("EP: анги бүрийн төлөөлөх утга (жинхэнэ баталгаа)")
    void basePriceInsideClasses(int age, int expected) {
        assertEquals(expected, tp.basePrice(age), "нас=" + age);
    }

    @ParameterizedTest(name = "finalPrice({0},{1},{2}) = {3}")
    @CsvSource({
        "30, false, 1, 10000",
        "30, true, 1, 12000",
        "12, true, 1, 6000",
        "65, true, 1, 4800",
        "3, true, 1, 0"
    })
    @DisplayName("F1: weekend үнэн бол суурь үнэ дээр ЯГ 20% нэмэгдэл")
    void finalPriceWeekendSurcharge(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize), "нас=" + age);
    }

    @ParameterizedTest(name = "finalPrice({0},{1},{2}) = {3}")
    @CsvSource({
        "30, false, 10, 8500",
        "12, false, 10, 4250",
        "70, false, 10, 3400",
        "3, false, 10, 0"
    })
    @DisplayName("F5: бүлэг >= 10 бол суурь үнээс ЯГ 15% хөнгөлөлт")
    void finalPriceGroupDiscount(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize), "нас=" + age);
    }

    @ParameterizedTest(name = "finalPrice({0},{1},{2}) = {3}")
    @CsvSource({
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, true, 9, 12000",
        "30, true, 10, 10200"
    })
    @DisplayName("BVA: бүлгийн зааг 9/10 + нэмэгдэлтэй/нэмэгдэлгүй хоёр тал")
    void finalPriceAtGroupBoundaries(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize), "groupSize=" + groupSize);
    }

    @ParameterizedTest(name = "finalPrice: нас {0} -> IAE")
    @ValueSource(ints = {-1, 121})
    @DisplayName("E1/E6: хүчингүй нас finalPrice-д дамжин exception")
    void finalPriceInvalidAgeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, true, 1));
    }

    @ParameterizedTest(name = "finalPrice: groupSize {0} -> IAE")
    @ValueSource(ints = {-5, 0})
    @DisplayName("F3: бүлгийн хэмжээ < 1 exception")
    void finalPriceInvalidGroupSizeThrows(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("E2+F1+F5: багачууд үнэгүй — бүлэг/амралтын өдөр ч 0 хэвээр")
    void finalPriceToddlerAlwaysFree() {
        assertEquals(0, tp.finalPrice(3, true, 10));
    }

    /* ------------------------------------------------------------------
     * Хэсэг 4 (PIT): амьд мутант байхгүй (32/32 = 100%) тул тестийн хүчийг
     * ЦЭВЭРХЭН нэмэгдүүлэв: бүх ангийн × weekend × бүлгийн МАТРИЦ.
     * Хүлээгдэх утгуудыг спецификацийн томьёогоор (суурь -> +20% -> -15%)
     * гараар бодож CsvSource-д бичсэн: Java-кодыг "үнэн" аваагүй.
     * ------------------------------------------------------------------ */

    @ParameterizedTest(name = "finalPrice({0},{1},{2}) = {3} [матриц]")
    @CsvSource({
        "3, false, 1, 0",
        "3, false, 9, 0",
        "3, false, 10, 0",
        "3, false, 50, 0",
        "3, true, 1, 0",
        "3, true, 9, 0",
        "3, true, 10, 0",
        "3, true, 50, 0",
        "12, false, 1, 5000",
        "12, false, 9, 5000",
        "12, false, 10, 4250",
        "12, false, 50, 4250",
        "12, true, 1, 6000",
        "12, true, 9, 6000",
        "12, true, 10, 5100",
        "12, true, 50, 5100",
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, false, 50, 8500",
        "30, true, 1, 12000",
        "30, true, 9, 12000",
        "30, true, 10, 10200",
        "30, true, 50, 10200",
        "70, false, 1, 4000",
        "70, false, 9, 4000",
        "70, false, 10, 3400",
        "70, false, 50, 3400",
        "70, true, 1, 4800",
        "70, true, 9, 4800",
        "70, true, 10, 4080",
        "70, true, 50, 4080"
    })
    void finalPriceFullSpecMatrix(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize), "нас=" + age);
    }

    @Test
    @DisplayName("E1+E6: хүчингүй нас БҮРТ (-50..-1, 121..150) exception")
    void basePriceRejectsEveryAgeOutOfRange() {
        for (int age = -50; age < 0; age++) {
            final int currentAge = age;
            assertThrows(IllegalArgumentException.class, () -> tp.basePrice(currentAge),
                    "нас=" + currentAge);
        }
        for (int age = 121; age <= 150; age++) {
            final int currentAge = age;
            assertThrows(IllegalArgumentException.class, () -> tp.basePrice(currentAge),
                    "нас=" + currentAge);
        }
    }

    @Test
    @DisplayName("F3: бүлгийн хэмжээ 1-ээс БҮР бага байвал exception")
    void finalPriceRejectsEveryGroupSizeBelowOne() {
        for (int groupSize = -100; groupSize < 1; groupSize++) {
            final int currentSize = groupSize;
            assertThrows(IllegalArgumentException.class,
                    () -> tp.finalPrice(30, true, currentSize), "groupSize=" + currentSize);
        }
    }
}
