package id.justfazz.kasir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import id.justfazz.kasir.data.TransactionRepository
import id.justfazz.kasir.data.local.KasirDatabaseProvider
import id.justfazz.kasir.ui.TransactionsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = KasirDatabaseProvider.get(applicationContext)
        val repository = TransactionRepository(database)

        setContent {
            MaterialTheme {
                Surface {
                    val stableRepository = remember { repository }
                    TransactionsScreen(repository = stableRepository)
                }
            }
        }
    }
}
