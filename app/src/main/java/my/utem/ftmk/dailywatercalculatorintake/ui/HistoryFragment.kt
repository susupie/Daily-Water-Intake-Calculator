package my.utem.ftmk.dailywatercalculatorintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryFragment : Fragment() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        rvHistory = view.findViewById(R.id.rv_history)
        tvEmptyHistory = view.findViewById(R.id.tv_empty_history)

        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        adapter = HistoryAdapter(emptyList())
        rvHistory.adapter = adapter

        loadHistoryData()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadHistoryData()
    }

    private fun loadHistoryData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getDatabase(requireContext()).waterHistoryDao()
            val list = dao.getAllHistory()

            withContext(Dispatchers.Main) {
                if (list.isEmpty()) {
                    rvHistory.visibility = View.GONE
                    tvEmptyHistory.visibility = View.VISIBLE
                } else {
                    rvHistory.visibility = View.VISIBLE
                    tvEmptyHistory.visibility = View.GONE
                    adapter.updateData(list)
                }
            }
        }
    }
}
