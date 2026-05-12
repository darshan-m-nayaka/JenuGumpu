package com.jenugumpu.app.presentation.batch

import android.graphics.Bitmap
import android.graphics.Color
import android.util.LruCache
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.jenugumpu.app.databinding.ItemBatchBinding
import com.jenugumpu.app.domain.model.HoneyBatch

class BatchAdapter(
    private val onDelete: (HoneyBatch) -> Unit
) : ListAdapter<HoneyBatch, BatchAdapter.BatchViewHolder>(DiffCallback) {

    private val qrCache = LruCache<String, Bitmap>(64)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BatchViewHolder {
        val binding = ItemBatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BatchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BatchViewHolder(private val binding: ItemBatchBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var qrVisible = false

        fun bind(batch: HoneyBatch) {
            binding.tvBatchCode.text = batch.batchCode
            binding.tvGrade.text = "Grade ${batch.grade}"
            binding.tvColor.text = batch.colorName
            binding.tvMoisture.text = "${String.format("%.1f", batch.moisturePct)}%"
            binding.tvAdvice.text = batch.advice
            binding.tvAdvice.isVisible = batch.advice.isNotBlank()

            val gradeColor = when (batch.grade) {
                "A" -> binding.root.context.getColor(com.jenugumpu.app.R.color.grade_a)
                "B" -> binding.root.context.getColor(com.jenugumpu.app.R.color.grade_b)
                else -> binding.root.context.getColor(com.jenugumpu.app.R.color.grade_c)
            }
            binding.tvGrade.setBackgroundColor(gradeColor)

            qrVisible = false
            binding.ivQrCode.isVisible = false
            binding.ivQrCode.setImageDrawable(null)

            binding.btnViewQr.setOnClickListener {
                qrVisible = !qrVisible
                if (qrVisible) {
                    if (binding.ivQrCode.drawable == null) {
                        val qr = getOrGenerateQr(batch.batchCode)
                        binding.ivQrCode.setImageBitmap(qr)
                    }
                    binding.ivQrCode.isVisible = true
                } else {
                    binding.ivQrCode.isVisible = false
                }
            }

            binding.btnDelete.setOnClickListener { onDelete(batch) }
        }
    }

    private fun getOrGenerateQr(code: String): Bitmap {
        qrCache.get(code)?.let { return it }
        val bitmap = generateQrBitmap(code)
        qrCache.put(code, bitmap)
        return bitmap
    }

    private fun generateQrBitmap(code: String): Bitmap {
        val writer = MultiFormatWriter()
        val bitMatrix: BitMatrix = writer.encode(code, BarcodeFormat.QR_CODE, 400, 400)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                pixels[y * width + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap
    }

    companion object DiffCallback : DiffUtil.ItemCallback<HoneyBatch>() {
        override fun areItemsTheSame(o: HoneyBatch, n: HoneyBatch) = o.id == n.id
        override fun areContentsTheSame(o: HoneyBatch, n: HoneyBatch) = o == n
    }
}
