import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun SapaanPelapor(nama: String) {
    Text(
        text = "halo, $nama",
        fontSize = 24.sp,
    )
}

@Composable
fun App(){
    SapaanPelapor(nama = "Daniel")
}