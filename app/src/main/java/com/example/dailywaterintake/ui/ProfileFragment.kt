package com.example.dailywaterintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.dailywaterintake.R

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        view.findViewById<Button>(R.id.btn_save_profile).setOnClickListener {
            Toast.makeText(requireContext(), "Profile saved successfully! 👤", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}
