package com.example.dailywaterintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.dailywaterintake.R

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        view.findViewById<Button>(R.id.btn_add_250).setOnClickListener {
            Toast.makeText(requireContext(), "Added 250 ml 💧", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<Button>(R.id.btn_add_500).setOnClickListener {
            Toast.makeText(requireContext(), "Added 500 ml 💧", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<Button>(R.id.btn_add_custom).setOnClickListener {
            findNavController().navigate(R.id.nav_calculator)
        }

        return view
    }
}
