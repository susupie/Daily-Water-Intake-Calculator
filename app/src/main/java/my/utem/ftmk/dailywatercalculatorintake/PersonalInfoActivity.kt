package my.utem.ftmk.dailywatercalculatorintake

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager
import com.google.android.material.textfield.TextInputEditText

class PersonalInfoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_info)

        val etName = findViewById<TextInputEditText>(R.id.et_personal_name)
        val etAge = findViewById<TextInputEditText>(R.id.et_personal_age)
        val btnStart = findViewById<AppCompatButton>(R.id.btnPersonalStart)

        val prefManager = SharedPrefManager.getInstance(this)
        etName.setText(prefManager.getUserName())
        if (prefManager.getUserAge() > 0) {
            etAge.setText(prefManager.getUserAge().toString())
        }

        btnStart.setOnClickListener {
            val name = etName.text.toString().trim()
            val ageStr = etAge.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Please enter your name"
                return@setOnClickListener
            }
            if (ageStr.isEmpty()) {
                etAge.error = "Please enter your age"
                return@setOnClickListener
            }

            val age = ageStr.toIntOrNull() ?: 21
            prefManager.saveUserProfile(name, age, prefManager.getUserWeight(), prefManager.getDailyGoal())

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
