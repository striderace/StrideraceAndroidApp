package com.walkearn.utils.countrycode.fragment

import android.app.Activity
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.walkearn.R
import com.walkearn.data.pojo.CountryCode
import com.walkearn.databinding.CountrycodeFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.countrycode.adapter.CountryCodeAdapter
import com.walkearn.utils.extension.changeStatusBarColor
import dagger.hilt.android.AndroidEntryPoint
import java.nio.charset.Charset

@AndroidEntryPoint
class CountryCodeFragment : BaseFragment<CountrycodeFragmentBinding>(),
                            CountryCodeAdapter.CoutryCodeInterface {

    private var gson: Gson? = null

    private lateinit var countryCodeAdapter: CountryCodeAdapter

    lateinit var manager: LinearLayoutManager

    override fun bindData() {
        countryCodeAdapter = CountryCodeAdapter(false)
        gson = Gson()
        setAdapter()
        setUpEditText()
        binding.imageViewBack.setOnClickListener {
            navigator.goBack()
        }
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(true).showBackButton(true)
            .setToolbarTitle(getString(R.string.title_country_code)).build()
    }

    private fun setUpEditText() = with(binding) {
        editTextSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchByName(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun searchByName(query: String) {
        countryCodeAdapter.search(query)
    }

    private fun setAdapter() {
        countryCodeAdapter =
            CountryCodeAdapter(arguments?.getBoolean("is_hide_country_code") ?: false)
        val s = loadJsonFromAsset()
        val countryCode: CountryCode? = gson?.fromJson(s.toString(), CountryCode::class.java)
        countryCode?.countryCodes?.let { countryCodeAdapter.addList(it) }
        countryCodeAdapter.setListener(this)
        binding.recyclerViewCountryCode.layoutManager =
            LinearLayoutManager(requireActivity(), RecyclerView.VERTICAL, false)
        binding.recyclerViewCountryCode.adapter = countryCodeAdapter
    }


    override fun onClick(code: CountryCode) {
        hideKeyBoard()
        activity?.setResult(Activity.RESULT_OK, Intent().apply {
            putExtra("code", code.callingCode)
            putExtra("flag", code.nameShort)
            putExtra("name", code.name)
        })
        activity?.finish()
    }

    private fun loadJsonFromAsset(): String? {
        var json: String? = null
        try {
            val temp = requireActivity().assets.open("coutryCode")
            val size = temp.available()
            val butter = ByteArray(size)
            temp.read(butter)
            temp.close()
            json = String(butter, Charset.forName("UTF-8"))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        return json
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): CountrycodeFragmentBinding {
        return CountrycodeFragmentBinding.inflate(inflater)
    }

    override fun onResume() {
        super.onResume()
        requireActivity().changeStatusBarColor(
            ContextCompat.getColor(requireContext(), R.color.black), false
        )
    }
}