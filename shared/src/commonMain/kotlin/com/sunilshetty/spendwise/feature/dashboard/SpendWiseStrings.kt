package com.sunilshetty.spendwise.feature.dashboard

import androidx.compose.runtime.Composable
import com.sunilshetty.spendwise.core.model.ExpenseCategory
import com.sunilshetty.spendwise.generated.resources.Res
import com.sunilshetty.spendwise.generated.resources.category_bills
import com.sunilshetty.spendwise.generated.resources.category_food
import com.sunilshetty.spendwise.generated.resources.category_health
import com.sunilshetty.spendwise.generated.resources.category_other
import com.sunilshetty.spendwise.generated.resources.category_shopping
import com.sunilshetty.spendwise.generated.resources.category_transport
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun expenseCategoryName(category: ExpenseCategory): String = stringResource(
    when (category) {
        ExpenseCategory.FOOD -> Res.string.category_food
        ExpenseCategory.TRANSPORT -> Res.string.category_transport
        ExpenseCategory.BILLS -> Res.string.category_bills
        ExpenseCategory.SHOPPING -> Res.string.category_shopping
        ExpenseCategory.HEALTH -> Res.string.category_health
        ExpenseCategory.OTHER -> Res.string.category_other
    },
)
