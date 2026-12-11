package com.example.automap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import android.content.Context
import android.view.inputmethod.InputMethodManager

class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()

    private lateinit var tvName: TextView
    private lateinit var tvCar: TextView
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var etName: TextInputEditText
    private lateinit var etCar: TextInputEditText
    private lateinit var layoutName: TextInputLayout
    private lateinit var layoutCar: TextInputLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvName = view.findViewById(R.id.tvName)
        tvCar = view.findViewById(R.id.tvCar)
        btnEdit = view.findViewById(R.id.btnEdit)
        btnSave = view.findViewById(R.id.btnSave)
        etName = view.findViewById(R.id.etName)
        etCar = view.findViewById(R.id.etCar)
        layoutName = view.findViewById(R.id.layoutName)
        layoutCar = view.findViewById(R.id.layoutCar)

        btnEdit.setOnClickListener {
            showEditMode()
        }

        btnSave.setOnClickListener {
            val newName = etName.text.toString()
            val newCar = etCar.text.toString()
            if (newName.isNotBlank() && newCar.isNotBlank()) {
                viewModel.saveUser(newName, newCar)
                hideEditMode()
            }
        }

        val ivAvatar = view.findViewById<android.widget.ImageView>(R.id.ivAvatar)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.userName.collect { name ->
                        tvName.text = name
                        etName.setText(name)

                        val bitmap = com.example.automap.utils.AvatarUtils.createAvatarBitmap(name)
                        ivAvatar.setImageBitmap(bitmap)
                    }
                }
                launch {
                    viewModel.carModel.collect { car ->
                        tvCar.text = car
                        etCar.setText(car)
                    }
                }
            }
        }
    }

    private fun showEditMode() {
        tvName.isVisible = false
        tvCar.isVisible = false
        btnEdit.isVisible = false

        layoutName.isVisible = true
        layoutCar.isVisible = true
        btnSave.isVisible = true
    }

    private fun hideEditMode() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(requireView().windowToken, 0)

        tvName.isVisible = true
        tvCar.isVisible = true
        btnEdit.isVisible = true

        layoutName.isVisible = false
        layoutCar.isVisible = false
        btnSave.isVisible = false
    }
}