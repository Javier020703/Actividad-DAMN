package com.example.actividad4.ui.main.productos

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.actividad4.R
import com.example.actividad4.databinding.FragmentCatalogoBinding

class CatalogoFragment : Fragment(R.layout.fragment_catalogo) {

    private var _binding: FragmentCatalogoBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCatalogoBinding.bind(view)

        val lista = listOf(
            Product("Vestido", "$25.000", R.drawable.vestido),
            Product("Sudadera", "$40.000", R.drawable.sudadera),
            Product("Tenis blancos", "$60.000", R.drawable.tenis),
            Product("Blusa", "$80.000", R.drawable.blusa)
        )

        binding.recyclerProductos.layoutManager =
            GridLayoutManager(requireContext(), 2)

        binding.recyclerProductos.adapter = ProductAdapter(lista)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}