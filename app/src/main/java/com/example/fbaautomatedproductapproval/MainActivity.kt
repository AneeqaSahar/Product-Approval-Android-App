package com.example.fbaautomatedproductapproval

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import com.example.fbaautomatedproductapproval.ui.theme.FBAAutomatedProductApprovalTheme
import com.example.fbaautomatedproductapproval.ui.theme.DarkBlue
import com.example.fbaautomatedproductapproval.ui.theme.AmazonOrange
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FBAAutomatedProductApprovalTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Leverify – FBA Product Approval",
                                    color = Color.White
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = DarkBlue
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    var page by remember { mutableStateOf("FORM") }
                    var lastResult by remember { mutableStateOf<ResultData?>(null) }
                    if (page == "FORM") {
                        ProductApprovalForm(
                            modifier = Modifier.padding(innerPadding),
                            onEvaluate = { result ->
                                lastResult = result
                                page = "RESULTS"
                            }
                        )
                    } else if (page == "RESULTS") {
                        ResultsPage(
                            result = lastResult!!,
                            onBack = { page = "FORM" }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductApprovalForm(modifier: Modifier = Modifier, onEvaluate: (ResultData) -> Unit) {
    val scrollState = rememberScrollState()
    var asin by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    // Product category dropdown
    val categories = listOf("Electronics", "Home & Kitchen", "Books", "Beauty", "Toys", "Grocery", "Office Products", "Clothing", "Automotive", "Sports", "Garden", "Pet Supplies")
    var categoryExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    // Supplier dropdown
    val suppliers = listOf("Alibaba", "Walmart", "Target", "Costco", "Sam's Club", "Dollar Tree", "BJ's Wholesale", "Home Depot", "Lowe's")
    var supplierExpanded by remember { mutableStateOf(false) }
    var selectedSupplier by remember { mutableStateOf(suppliers[0]) }
    var cost by remember { mutableStateOf("") }
    var shipping by remember { mutableStateOf("") }
    var taxes by remember { mutableStateOf("") }
    var amazonFees by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var units by remember { mutableStateOf("") }

    // Dropdown state
    val orderTypes = listOf("Forecasted", "Growth")
    var expanded by remember { mutableStateOf(false) }
    var selectedOrderType by remember { mutableStateOf(orderTypes[0]) }

    // Validation and result state
    var showErrors by remember { mutableStateOf(false) }
    var errorFields by remember { mutableStateOf(setOf<String>()) }
    var result by remember { mutableStateOf<ResultData?>(null) }
    var resultCardVisible by remember { mutableStateOf(false) }

    fun validateFields(): Boolean {
        val fields = listOf(
            "asin" to asin, "productName" to productName, "productCategory" to selectedCategory, "supplier" to selectedSupplier,
            "cost" to cost, "shipping" to shipping, "taxes" to taxes, "amazonFees" to amazonFees,
            "sellingPrice" to sellingPrice, "units" to units
        )
        val missing = fields.filter { it.second.isBlank() }.map { it.first }.toSet()
        errorFields = missing
        return missing.isEmpty()
    }

    fun calculateResults(): ResultData? {
        // Parse to Double or fallback to 0.0 (shouldn't happen due to validation)
        val costVal = cost.toDoubleOrNull() ?: 0.0
        val shippingVal = shipping.toDoubleOrNull() ?: 0.0
        val taxesVal = taxes.toDoubleOrNull() ?: 0.0
        val amazonFeesVal = amazonFees.toDoubleOrNull() ?: 0.0
        val sellingVal = sellingPrice.toDoubleOrNull() ?: 0.0
        val unitsVal = units.toDoubleOrNull() ?: 0.0
        
        val totalCost = (costVal + shippingVal + taxesVal + amazonFeesVal) * unitsVal
        val netProfit = (sellingVal * unitsVal) - totalCost
        val grossProfit = (sellingVal * unitsVal) - totalCost
        val revenue = sellingVal * unitsVal
        val netMargin = if (revenue == 0.0) 0.0 else (netProfit / revenue) * 100.0
        val roi = if (totalCost == 0.0) 0.0 else (netProfit / totalCost) * 100.0
        val perUnitProfit = if (unitsVal == 0.0) 0.0 else netProfit / unitsVal
        val perUnitMargin = if (sellingVal == 0.0) 0.0 else (perUnitProfit / sellingVal) * 100.0
        return ResultData(netProfit, grossProfit, netMargin, roi, perUnitProfit, perUnitMargin, selectedOrderType)
    }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = asin,
            onValueChange = { asin = it },
            label = { Text("ASIN") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("asin"),
            singleLine = true
        )
        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("productName"),
            singleLine = true
        )
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Product Category") },
                trailingIcon = {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                },
                isError = showErrors && errorFields.contains("productCategory"),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            DropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            selectedCategory = cat
                            categoryExpanded = false
                        }
                    )
                }
            }
        }
        ExposedDropdownMenuBox(
            expanded = supplierExpanded,
            onExpandedChange = { supplierExpanded = !supplierExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedSupplier,
                onValueChange = {},
                readOnly = true,
                label = { Text("Supplier") },
                trailingIcon = {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                },
                isError = showErrors && errorFields.contains("supplier"),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            DropdownMenu(
                expanded = supplierExpanded,
                onDismissRequest = { supplierExpanded = false }
            ) {
                suppliers.forEach { sup ->
                    DropdownMenuItem(
                        text = { Text(sup) },
                        onClick = {
                            selectedSupplier = sup
                            supplierExpanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = cost,
            onValueChange = { cost = it },
            label = { Text("Cost") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("cost"),
            singleLine = true
        )
        OutlinedTextField(
            value = shipping,
            onValueChange = { shipping = it },
            label = { Text("Shipping") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("shipping"),
            singleLine = true
        )
        OutlinedTextField(
            value = taxes,
            onValueChange = { taxes = it },
            label = { Text("Taxes") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("taxes"),
            singleLine = true
        )
        OutlinedTextField(
            value = amazonFees,
            onValueChange = { amazonFees = it },
            label = { Text("Amazon Fees") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("amazonFees"),
            singleLine = true
        )
        OutlinedTextField(
            value = sellingPrice,
            onValueChange = { sellingPrice = it },
            label = { Text("Selling Price") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("sellingPrice"),
            singleLine = true
        )
        OutlinedTextField(
            value = units,
            onValueChange = { units = it },
            label = { Text("Units") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            isError = showErrors && errorFields.contains("units"),
            singleLine = true
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedOrderType,
                onValueChange = {},
                readOnly = true,
                label = { Text("Order Type") },
                trailingIcon = {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                orderTypes.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedOrderType = option
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                showErrors = true
                if (validateFields()) {
                    val results = calculateResults()
                    if (results != null) {
                        onEvaluate(results)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmazonOrange,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Evaluate Product")
        }
    }
}

data class ResultData(
    val netProfit: Double,
    val grossProfit: Double,
    val netMargin: Double,
    val roi: Double,
    val perUnitProfit: Double,
    val perUnitMargin: Double,
    val orderType: String
)

enum class ApprovalCardState { Approved, Rejected }


@Composable
fun ResultsPage(result: ResultData, onBack: () -> Unit) {
    // Show Approval card based on conditions
    val approvalState = remember {
        val nav = result.netMargin
        val orderType = result.orderType
        when {
            (orderType == "Forecasted" && nav >= 12.0) -> ApprovalCardState.Approved
            (orderType == "Growth" && nav >= 14.0) -> ApprovalCardState.Approved
            else -> ApprovalCardState.Rejected
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3E7EF))
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(top = 96.dp, start = 16.dp, end = 16.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        if (approvalState == ApprovalCardState.Approved)
            ApprovalMessageCard(true)
        else
            ApprovalMessageCard(false)
        Spacer(Modifier.height(22.dp))
        Text("Calculation Results", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        val amazonBlue = Color(0xFF146eb4)
        val amazonGold = Color(0xFFFF9900)
        val amazonLightGold = Color(0xFFFFB84D)
        val amazonDark = Color(0xFF232F3E)
        val amazonGreen = Color(0xFF008060)
        val amazonRed = Color(0xFFB12704)
        val cardsData = listOf(
            Triple("Net Profit", "${"%.2f".format(result.netProfit)}", amazonGold to "$"),
            Triple("Gross Profit", "${"%.2f".format(result.grossProfit)}", amazonGreen to "$"),
            Triple("Net Margin", "${"%.2f".format(result.netMargin)}", amazonLightGold to "%"),
            Triple("ROI", "${"%.2f".format(result.roi)}", amazonRed to "%"),
            Triple("Per-Unit Profit", "${"%.2f".format(result.perUnitProfit)}", amazonBlue to "$"),
            Triple("Per-Unit Margin", "${"%.2f".format(result.perUnitMargin)}", amazonDark to "%")
        )
        for (row in cardsData.chunked(2)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for ((title, value, info) in row) {
                    ResultMetricCard(
                        title = title,
                        value = value,
                        unit = info.second,
                        fillColor = info.first
                    )
                }
                if (row.size == 1) Spacer(modifier = Modifier.size(140.dp).padding(4.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = AmazonOrange, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Back")
        }
        }
    }
}

@Composable
fun ApprovalMessageCard(isApproved: Boolean) {
    val bgColor = if (isApproved) Color(0xFF28A745) else Color(0xFFB12704)
    val message = if (isApproved) "Approved for Order Placement" else "Not Approved for Order Placement"
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box(Modifier.padding(18.dp), contentAlignment = Alignment.Center) {
            Text(
                text = message,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun ResultMetricCard(title: String, value: String, unit: String, fillColor: Color) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = fillColor),
        modifier = Modifier
            .size(140.dp)
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text("$value$unit", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductApprovalFormPreview() {
    FBAAutomatedProductApprovalTheme {
        ProductApprovalForm(onEvaluate = {})
    }
}