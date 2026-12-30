package my.utem.ftmk.dailywatercalculatorintake

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager

class PersonalInfoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_info)

        val etName = findViewById<TextInputEditText>(R.id.et_personal_name)
        val etAge = findViewById<TextInputEditText>(R.id.et_personal_age)
        val btnStart = findViewById<AppCompatButton>(R.id.btnPersonalStart)

        val prefManager = SharedPrefManager.getInstance(this)
        etName.setText(prefManager.getUserName())
        val savedAge = prefManager.getUserAge()
        if (savedAge > 0) {
            etAge.setText(savedAge.toString())
        }

        btnStart.setOnClickListener {
            val name = etName.text.toString().trim()
            val ageStr = etAge.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Please enter your name"
                return@setOnClickListener
            }

            val age = ageStr.toIntOrNull()
            if (age == null || age <= 0 || age > 120) {
                etAge.error = "Please enter a valid age"
                return@setOnClickListener
            }

            prefManager.saveUserProfile(name, prefManager.getUserWeight(), prefManager.getDailyGoal())
            prefManager.saveUserAge(age)

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}