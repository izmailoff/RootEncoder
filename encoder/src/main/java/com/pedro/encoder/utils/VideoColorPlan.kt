/*
 * Copyright (C) 2024 pedroSG94.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pedro.encoder.utils

import android.media.MediaCodecInfo
import android.media.MediaFormat

/**
 * [[topic:hdr-hlg10]] What colour signalling one video encode gets, as a pure decision so it is
 * unit-tested: the MediaFormat KEY_COLOR_* values, the HEVC profile, and the values the SPS VUI is
 * patched to (or null = leave the encoder's SPS alone).
 *
 *  - HDR (HLG10): BT.2020 primaries/matrix, HLG transfer, limited range, HEVC Main10. The SPS is
 *    patched to 9/18/9 (BT.2020 / ARIB STD-B67 / BT.2020 NCL) — NEVER to BT.709 — because some
 *    hardware encoders ignore KEY_COLOR_* when writing the VUI. HDR is HEVC-only; anything else is
 *    refused by [forEncode].
 *  - forceBt709Color (SDR): BT.709 / SDR video / limited, SPS patched to 1/1/1 (the fork's existing
 *    behaviour, unchanged).
 *  - neither: no colour keys, SPS untouched, profile as given.
 */
data class VideoColorPlan(
  /** MediaFormat.COLOR_STANDARD_*, or null to not set the key. */
  val colorStandard: Int?,
  /** MediaFormat.COLOR_TRANSFER_*, or null. */
  val colorTransfer: Int?,
  /** MediaFormat.COLOR_RANGE_*, or null. */
  val colorRange: Int?,
  /** Codec profile to configure (<= 0 = encoder default). HDR always gets HEVCProfileMain10. */
  val profile: Int,
  /** ISO/IEC 23091-2 colour_primaries / transfer_characteristics / matrix_coefficients to write
   *  into the SPS VUI, or null to leave the SPS as the encoder wrote it. */
  val spsColour: IntArray?,
) {
  companion object {
    const val PRIMARIES_BT709 = 1
    const val TRANSFER_BT709 = 1
    const val MATRIX_BT709 = 1
    const val PRIMARIES_BT2020 = 9
    const val TRANSFER_HLG = 18
    const val MATRIX_BT2020_NCL = 9

    @JvmStatic
    fun forEncode(mime: String, profile: Int, forceBt709: Boolean, hdrHlg10: Boolean): VideoColorPlan {
      if (hdrHlg10) {
        require(mime == CodecUtil.H265_MIME) { "HDR (HLG10) needs HEVC, got $mime" }
        return VideoColorPlan(
          colorStandard = MediaFormat.COLOR_STANDARD_BT2020,
          colorTransfer = MediaFormat.COLOR_TRANSFER_HLG,
          colorRange = MediaFormat.COLOR_RANGE_LIMITED,
          // Always Main10: an 8-bit profile under HLG would be SDR pixels labelled HDR.
          profile = MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10,
          spsColour = intArrayOf(PRIMARIES_BT2020, TRANSFER_HLG, MATRIX_BT2020_NCL),
        )
      }
      if (forceBt709) {
        return VideoColorPlan(
          colorStandard = MediaFormat.COLOR_STANDARD_BT709,
          colorTransfer = MediaFormat.COLOR_TRANSFER_SDR_VIDEO,
          colorRange = MediaFormat.COLOR_RANGE_LIMITED,
          profile = profile,
          spsColour = intArrayOf(PRIMARIES_BT709, TRANSFER_BT709, MATRIX_BT709),
        )
      }
      return VideoColorPlan(null, null, null, profile, null)
    }
  }
}
