package com.smsecurity.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smsecurity.app.R
import com.smsecurity.app.models.ProtectionLog

class ProtectionLogAdapter(private var logs: MutableList<ProtectionLog>) : 
    RecyclerView.Adapter<ProtectionLogAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val logTimestamp: TextView = itemView.findViewById(R.id.logTimestamp)
        val logStatus: TextView = itemView.findViewById(R.id.logStatus)
        val logThreatType: TextView = itemView.findViewById(R.id.logThreatType)
        val logSource: TextView = itemView.findViewById(R.id.logSource)
        val logDetails: TextView = itemView.findViewById(R.id.logDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_protection_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = logs[position]
        
        holder.logTimestamp.text = log.timestamp
        holder.logStatus.text = getSeverityIcon(log.severity) + " " + log.severity
        holder.logThreatType.text = getActionIcon(log.action) + " " + log.action.replace("_", " ")
        holder.logSource.text = "Protection Log #${log.id}"
        holder.logDetails.text = log.details
        
        // Set text color based on severity
        val color = when (log.severity) {
            "HIGH" -> android.graphics.Color.parseColor("#FF3D00")
            "WARNING" -> android.graphics.Color.parseColor("#FFB300")
            "INFO" -> android.graphics.Color.parseColor("#00E676")
            else -> android.graphics.Color.parseColor("#6E7681")
        }
        holder.logStatus.setTextColor(color)
    }
    
    private fun getSeverityIcon(severity: String): String {
        return when (severity) {
            "HIGH" -> "🚨"
            "WARNING" -> "⚠️"
            "INFO" -> "ℹ️"
            else -> "📊"
        }
    }
    
    private fun getActionIcon(action: String): String {
        return when (action) {
            "THREAT_BLOCKED" -> "🛡️"
            "SMS_SCANNED" -> "📱"
            "URL_ANALYZED" -> "🔍"
            "NOTIFICATION_SENT" -> "🔔"
            else -> "📊"
        }
    }

    override fun getItemCount(): Int = logs.size

    fun updateLogs(newLogs: List<ProtectionLog>) {
        logs.clear()
        logs.addAll(newLogs)
        notifyDataSetChanged()
    }
}