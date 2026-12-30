package my.utem.ftmk.dailywatercalculatorintake

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val btnGetStarted = findViewById<AppCompatButton>(R.id.btnGetStarted)
        val prefManager = SharedPrefManager.getInstance(this)

        val isLoggedIn = prefManager.getUserName().isNotBlank() && prefManager.getUserName() != "Ali"

        if (isLoggedIn) {
            // Hide button and auto-navigate to Home after 3 seconds
            btnGetStarted.visibility = View.GONE
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }, 3000)
        } else {
            // Show button for first-time / logged-out user
            btnGetStarted.visibility = View.VISIBLE
            btnGetStarted.setOnClickListener {
                startActivity(Intent(this, PersonalInfoActivity::class.java))
                finish()
            }
        }
    }
}
