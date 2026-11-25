import { reactive, watch } from 'vue'
import TTSV3 from '../service/ttsV3.js'
let ttsV3 = null
export function generateTTSV3 () {
    if(!ttsV3){
        ttsV3 = new TTSV3()
    }
    return ttsV3
}
