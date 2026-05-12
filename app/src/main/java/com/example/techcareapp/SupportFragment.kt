package com.example.techcareapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.techcareapp.R
import android.widget.BaseExpandableListAdapter
import android.widget.ExpandableListView
import android.widget.TextView

class SupportFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_support, container, false)

        val faqList = view.findViewById<ExpandableListView>(R.id.faq_list)

        val faqs = listOf(
            "How to submit a request?" to "Fill the form in Services and submit.",
            "What is the pickup method?" to "We pick up your device from your location."
        )

        val adapter = object : BaseExpandableListAdapter() {
            override fun getGroupCount() = faqs.size
            override fun getChildrenCount(groupPosition: Int) = 1
            override fun getGroup(groupPosition: Int) = faqs[groupPosition].first
            override fun getChild(groupPosition: Int, childPosition: Int) = faqs[groupPosition].second
            override fun getGroupId(groupPosition: Int) = groupPosition.toLong()
            override fun getChildId(groupPosition: Int, childPosition: Int) = childPosition.toLong()
            override fun hasStableIds() = true
            override fun isChildSelectable(groupPosition: Int, childPosition: Int) = true

            override fun getGroupView(groupPosition: Int, isExpanded: Boolean, convertView: View?, parent: ViewGroup?): View {
                val textView = TextView(requireContext()).apply {
                    text = getGroup(groupPosition).toString()
                    setPadding(16, 16, 16, 16)
                    textSize = 18f
                }
                return textView
            }

            override fun getChildView(groupPosition: Int, childPosition: Int, isLastChild: Boolean, convertView: View?, parent: ViewGroup?): View {
                val textView = TextView(requireContext()).apply {
                    text = getChild(groupPosition, childPosition).toString()
                    setPadding(32, 8, 16, 8)
                }
                return textView
            }
        }

        faqList.setAdapter(adapter)

        return view
    }
}