package com.smsecurity.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smsecurity.app.R
import com.smsecurity.app.models.ThreatLog

class ThreatLogAdapter(private val threatLogs: List<ThreatLog>) : 
    RecyclerView.Adapter<ThreatLogAdapter.ThreatLogViewHolder>() {
    
    class ThreatLogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val urlText: TextView = itemView.findViewById(R.id.urlText)
        val riskLevelText: TextView = itemView.findViewById(R.id.riskLevelText)
        val senderText: TextView = itemView.findViewById(R.id.senderText)
        val timestampText: TextView = itemView.findViewById(R.id.timestampText)
        val confidenceText: TextView = itemView.findViewById(R.id.confidenceText)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThreatLogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_threat_log, parent, false)
        return ThreatLogViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ThreatLogViewHolder, position: Int) {
        val threatLog = threatLogs[position]
        
        holder.urlText.text = threatLog.url
        holder.riskLevelText.text = threatLog.riskLevel
        holder.riskLevelText.setTextColor(threatLog.getRiskColor())
        holder.senderText.text = "From: ${threatLog.sender}"
        holder.timestampText.text = threatLog.getFormattedTimestamp()
        
        if (threatLog.error != null) {
            holder.confidenceText.text = "Analysis Failed"
            holder.confidenceText.setTextColor(android.graphics.Color.GRAY)
        } else {
            holder.confidenceText.text = "Confidence: ${(threatLog.confidence * 100).toInt()}%"
        }
    }
    
    override fun getItemCount(): Int = threatLogs.size
}