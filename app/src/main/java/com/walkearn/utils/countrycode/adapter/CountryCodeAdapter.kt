package com.walkearn.utils.countrycode.adapter


import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.data.pojo.CountryCode
import com.walkearn.databinding.CountrycodeItemBinding
import java.util.Locale


class CountryCodeAdapter(val isHideCodeShow: Boolean) :
    RecyclerView.Adapter<CountryCodeAdapter.CountryCodeViewHolder>() {

    private var countryCode: MutableList<CountryCode> = mutableListOf()
    private var copyList: MutableList<CountryCode> = mutableListOf()
    private var codeInterface: CoutryCodeInterface? = null


    @SuppressLint("NotifyDataSetChanged")
    fun addList(countryCodes: MutableList<CountryCode>) {
        countryCode.addAll(countryCodes)
        copyList.addAll(countryCodes)
        notifyDataSetChanged()
    }

    fun setListener(countryCodeInterface: CoutryCodeInterface) {
        this.codeInterface = countryCodeInterface
    }

    fun clearListener() {
        this.codeInterface = null
    }

    @SuppressLint("NotifyDataSetChanged")
    fun search(code: String) {
        countryCode.clear()
        if (code.isEmpty()) {
            countryCode.addAll(copyList)
        } else {
            for (item in copyList) {
                if ((item.callingCode)?.lowercase(Locale.getDefault())
                        ?.startsWith(code.lowercase(Locale.getDefault())) == true || (item.name)?.lowercase(
                        Locale.getDefault()
                    )?.startsWith(code.lowercase(Locale.getDefault())) == true
                ) {
                    countryCode.add(item)
                }
            }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryCodeViewHolder {
        return CountryCodeViewHolder(
            CountrycodeItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return this.countryCode.size
    }

    override fun onBindViewHolder(holder: CountryCodeViewHolder, position: Int) {
        holder.bind(countryCode.get(position))
    }


    inner class CountryCodeViewHolder(val binding: CountrycodeItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener { codeInterface?.onClick(countryCode[adapterPosition]) }
        }

        fun bind(item: CountryCode) {
            binding.textViewCountryName.text = item.name
            binding.textViewCountryCodeText.text = item.callingCode

            if (isHideCodeShow) {
                binding.textViewCountryCodeText.visibility = View.GONE
            } else {
                binding.textViewCountryCodeText.visibility = View.VISIBLE
            }
        }
    }

    interface CoutryCodeInterface {
        fun onClick(code: CountryCode)
    }

}