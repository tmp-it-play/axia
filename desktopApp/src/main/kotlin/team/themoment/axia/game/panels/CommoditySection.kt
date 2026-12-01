package team.themoment.axia.game.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import team.themoment.axia.simulation.economy.Commodity
import team.themoment.axia.simulation.economy.CommodityQuote
import team.themoment.axia.simulation.economy.CommodityShipment
import team.themoment.axia.theme.DossierColors
import team.themoment.axia.theme.DossierType
import team.themoment.axia.ui.dossier.DossierChoice
import team.themoment.axia.ui.dossier.DossierDisclosure
import team.themoment.axia.ui.dossier.SectionTitle
import team.themoment.axia.ui.dossier.StatRow
import team.themoment.axia.ui.dossier.metricTooltip
import java.time.LocalDate
import java.util.Locale

@Composable
internal fun CommoditySection(
    countryId: String,
    quotes: Map<Commodity, CommodityQuote>,
    date: LocalDate,
    supportedGrainTonnes: Double?,
    pageHeading: Boolean = false,
    countryName: (String) -> String,
) {
    if (pageHeading) LedgerHeading("상품 수급") else SectionTitle("상품 수급")
    var selected by remember(countryId) { mutableStateOf(Commodity.GRAIN) }
    val quote = quotes.getValue(selected)
    val balance = quote.countries.getValue(countryId)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Commodity.entries.forEach { commodity ->
            DossierChoice(commodity.label, selected = selected == commodity, onClick = { selected = commodity })
        }
    }
    StatRow("국제 가격지수 (시작 = 100)", String.format(Locale.KOREA, "%.1f", quote.priceIndex))
    if (selected == Commodity.GRAIN) {
        quote.cerealDomesticSupply[countryId]?.let {
            StatRow("연간 곡물 국내 공급 (2023년)", quantity(it.tonnes, "톤"))
            Hint("식용·사료·가공 등 모든 용도의 곡물을 포함합니다.")
        }
    }
    val period = quote.period
    if (period == null) {
        StatRow("시작 재고", quantity(balance.openingStock, selected.unit))
        Hint("월간 수급과 거래량은 첫 월 정산 후 표시됩니다.")
        return
    }

    Hint("${period.year}년 ${period.monthValue}월 수급 · ${date.monthValue}월 1일 정산 · 단위 ${selected.unit}")
    val monthlyUnit = "월간 ${selected.label} 수급을 ${selected.unit} 단위로 표시합니다."
    StatRow("기초 재고", quantity(balance.openingStock), tooltip = monthlyUnit)
    StatRow("생산", quantity(balance.production), tooltip = monthlyUnit)
    if (selected == Commodity.GRAIN && supportedGrainTonnes != null) {
        StatRow("생산 중 농가 가격차 보조 물량", quantity(supportedGrainTonnes), tooltip = monthlyUnit)
    }
    if (selected == Commodity.GRAIN && countryId !in quote.unreportedProduction) {
        val harvest = balance.harvestFactor
        if (harvest != null) {
            StatRow("평년 연간 수확 중 ${period.monthValue}월 몫", String.format(Locale.KOREA, "%.0f%%", harvest * 100.0 / 12.0))
            Hint("수확기에 농가와 유통 창고에 비축한 곡물은 비수기에 출하됩니다.")
        } else {
            Hint("이 나라의 평년 곡물 생산량은 매달 같습니다.")
        }
    }
    StatRow("수입", quantity(balance.imports), tooltip = monthlyUnit)
    StatRow("수출", quantity(balance.exports), tooltip = monthlyUnit)
    StatRow("수요", quantity(balance.demand), tooltip = monthlyUnit)
    StatRow("실제 소비", quantity(balance.consumption), tooltip = "한 달 수요 중 국내 공급과 수입으로 충당한 물량입니다.")
    val unmet = (balance.demand - balance.consumption).coerceAtLeast(0.0)
    StatRow(
        "미충족 수요",
        quantity(unmet),
        valueColor =
            if (unmet >=
                0.5
            ) {
                DossierColors.negative
            } else {
                DossierColors.ink
            },
        tooltip = "월간 수요에서 실제 소비를 뺀 부족분입니다.",
    )
    StatRow("기말 재고", quantity(balance.closingStock), tooltip = monthlyUnit)
    val routes =
        remember(countryId, quote.shipments) {
            quote.shipments.filter { it.exporter == countryId || it.importer == countryId }.sortedByDescending { it.quantity }
        }
    CommodityRoutes(countryId, selected, routes, countryName)
}

@Composable
private fun CommodityRoutes(
    countryId: String,
    commodity: Commodity,
    routes: List<CommodityShipment>,
    countryName: (String) -> String,
) {
    var expanded by remember(countryId, commodity) { mutableStateOf(false) }
    if (routes.isEmpty()) {
        Hint("이번 달에 성사된 ${commodity.label} 교역이 없습니다.")
        return
    }
    SectionTitle("거래 상대 · ${commodity.unit}")
    if (routes.size > ROUTE_PREVIEW) {
        DossierDisclosure(
            "전체 거래 ${routes.size}건",
            expanded,
            onClick = { expanded = !expanded },
        )
    }
    (if (expanded) routes else routes.take(ROUTE_PREVIEW)).forEach { shipment ->
        val exporting = shipment.exporter == countryId
        val partner = if (exporting) shipment.importer else shipment.exporter
        val route = if (exporting) "수출 · ${countryName(partner)}" else "수입 · ${countryName(partner)}"
        Row(
            Modifier.fillMaxWidth().metricTooltip("$route · ${commodity.label}", "이번 달 두 나라 사이에 인도된 물량을 ${commodity.unit} 단위로 표시합니다."),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                route,
                modifier = Modifier.weight(1f),
                style = DossierType.number(13.sp),
                color = DossierColors.inkMuted,
            )
            Text(quantity(shipment.quantity), style = DossierType.number(13.sp), color = DossierColors.ink)
        }
    }
}

private fun quantity(
    value: Double,
    unit: String = "",
): String = if (value > 0.0 && value < 1.0) "1$unit 미만" else String.format(Locale.KOREA, "%,.0f%s", value, unit)

private const val ROUTE_PREVIEW = 3
