package com.example.dentaku

import android.R
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dentaku.ui.theme.DentakuTheme
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import java.math.BigDecimal
import java.math.RoundingMode
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.*



class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DentakuTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Main(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    enum class Calmark(val mark: String){
        PLUS("+"),
        MINUS("-"),
        MULTIPLY("×"),
        DIVIDE("%")
    }


    fun cul(x: BigDecimal, y: BigDecimal, cul_mark: String = ""): String {
        val result = when (cul_mark) {

            "+", "-", "×" -> {
                var x_divide = when (cul_mark) {
                    "-" -> x.subtract(y).stripTrailingZeros().toPlainString()
                    "×" -> x.multiply(y).stripTrailingZeros().toPlainString()
                    else -> x.add(y).stripTrailingZeros().toPlainString()
                }
                if (x_divide.contains(".") == true) {
                    if (x_divide.length > 17) {
                        "桁あふれ"

                    } else x_divide

                } else if (x_divide.length > 16) {
                    "桁あふれ"
                } else x_divide

            }

            "%" -> {
                var x_divide = if (y != BigDecimal.ZERO) "0で割れません" else ""//try、catch、finallyのスコープは別なので共通で使えるようにここでX_divideを定義
                if(x_divide == ""){
                    try {//計算結果で割り切れないエラーが出た場合は値をEとする
                        x_divide = x.divide(y).stripTrailingZeros().toPlainString()
                        x_divide = if (x_divide.contains(".") == true) {
                            if (x_divide.length > 17)  "桁あふれ" else x_divide

                        } else if (x_divide.length > 16) {
                            "桁あふれ"
                        } else x_divide

                    } catch (e: ArithmeticException) {
                        //割り切れない数字には頭にEをつける
                        x_divide = x.divide(y, 16, RoundingMode.DOWN)
                                .stripTrailingZeros()//16桁になるように切り捨てし、末尾のゼロを消して文字列化
                                .toPlainString()
                        x_divide = if (x_divide.contains(".") == true) {//計算結果に小数点があるか
                            if (x_divide.length > 17) {//17桁よりあるか
                                "E" + x_divide.take(17)//take()によって先頭から数えて17文字目までを抜き出し最初にEをつける
                            } else "E" + x_divide

                        } else if (x_divide.length > 16) {//計算結果に小数点がなく16けたよりあるか
                            "E" + x_divide.take(16)
                        } else "E" + x_divide
                    }
                    x_divide
                }else x_divide
            }///////

            else -> "0"

        }

        Log.i("VVV", "${result.toString()} ${x.toString()} ${y.toString()}")
        return result
    }


    @Composable
    fun Main(modifier: Modifier = Modifier) {
        var cul_num by remember { mutableStateOf("") }//計算対象の変数
        var cul_Text by remember { mutableStateOf("") }//計算結果、入力式の変数
        var cul_message by remember { mutableStateOf("") }//エラー発生時のメッセージ表示

        var numA by remember { mutableStateOf("0") } //計算用数字1
        var numB by remember { mutableStateOf("0") }//: Int = 0//計算用数字2
        var cul_mark by remember { mutableStateOf("") }//計算用符号（+-%×)
        var result = "0"//計算結果保存用変数
        var showDialog by remember { mutableStateOf(false) }//エラーメッセージ表示設定用
        var errorText by remember { mutableStateOf("") }//エラーテキスト内容用

        @Composable
        fun AlertDialogSample() {//割り切れないなどのエラー発生時にメッセージを表示させる
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { false },
                    title = { Text("エラー") },
                    text = { Text(errorText) },

                    confirmButton = {
                        Button(onClick = { showDialog = false }) {
                            Text("OK")

                        }
                    }
                )
            }
        }



        fun checkCulNumLength(): Boolean {//入力桁数判断用関数
            return cul_num.length < 16//15桁までなら次の数字を入れる→16桁まで入力可能
        }

        fun buttonSet(i: Int) {//数字ボタンの設定用関数
            if (cul_Text.indexOf("0で割れません") != -1 || cul_num.indexOf("0で割れません") != -1) {
                cul_Text = ""
                cul_num = ""
            }
            if (checkCulNumLength() == true) {
                if (cul_num.indexOf(".") == -1 && cul_num == "0")//小数点がなくて0が入っていた場合
                {
                    cul_num = i.toString()
                } else {
                    if (cul_Text.indexOf("=") == -1 || cul_num.indexOf(".") != -1) {//計算結果の式に=がなかった場合もしくは計算対象に小数点があった場合
                        cul_num += i

                    } else if (cul_Text.indexOf("=") != -1 && cul_num.indexOf(".") == -1) {//計算結果の式に=があってかつcul_numに小数点がなかった場合
                        cul_Text = ""
                        cul_num = ""
                        numA = "0"
                        numB = "0"
                        cul_num += i
                    }
                }
            } else if (cul_Text.indexOf("=") != -1) {//計算結果の式に=があった場合
                cul_Text = ""
                cul_num = ""
                cul_num += i
            }

        }


        fun culMark(mark: String) {//演算子ボタンの設定関数
            if (cul_Text.indexOf("0で割れません") != -1 || cul_num.indexOf("0で割れません") != -1) {
                cul_Text = ""
                cul_num = ""
            }
            if (cul_num == "" && cul_Text == "") {//数字が何も入力されていなかった場合
                cul_num = "0"
                numA = cul_num
                cul_mark = mark
                cul_Text = "$numA$cul_mark"
            } else if (cul_Text.indexOf("=") != -1) {//前回の計算が=で完結していた場合
                Log.d("cal", "here")
                numA = cul_num
                numB = "0"
                cul_mark = mark
                cul_Text = "$numA$cul_mark"
                cul_num = ""
            } else if (cul_mark != "" && cul_num != "") {//何かしら演算子があって２つ目の数字が入力されている場合
                numB = cul_num
                result = cul(BigDecimal(numA), BigDecimal(numB), cul_mark)
                cul_mark = mark

                if (result.take(1) == "E") {
                    cul_num = result.drop(1)
                    errorText = "割り切れません"
                    showDialog = true
                    cul_Text = "$numA$cul_mark$numB="
                    cul_mark = ""
                } else if (result == "桁あふれ") {
                    errorText = result
                    cul_num = ""
                    showDialog = true
                    cul_num = numA
                    cul_Text = ""

                } else if (result == "0で割れません") {
                    cul_Text = "0で割れません"
                    cul_mark = ""
                    numB = "0"
                } else {
                    numA = result
                    cul_Text = "$numA$cul_mark"
                    cul_num = ""
                }
            } else if (cul_mark != "") {//何かしら演算子があって２つ目の数字が入力されていない場合
                if (mark != "-") {//-じゃない場合
                    cul_mark = mark
                    cul_Text = "$numA$cul_mark"
                } else if (mark == "-") {//-の場合は負数を作る可能性があるので下記の処理を行う
                    if (cul_num.indexOf("-") == -1) {
                        cul_num += mark
                    }
                }
            } else if (cul_mark == "") {//演算子が何も入力されていなかった時
                cul_mark = mark
                if (cul_num.last() == '.') {//入力数値の最終文字が小数点の場合は削除する
                    cul_num = cul_num.dropLast(1)
                }
                numA = cul_num
                cul_Text = "$cul_num$cul_mark"
                cul_num = ""
            }
        }

        @Composable
        fun setbutton(i: String,modifier: Modifier = Modifier) {
            Button(onClick = {
                buttonSet(i.toInt())
            },
                modifier = modifier
                )
            {
                Text(text = i, fontSize = 30.sp)
            }
        }


        LazyColumn(
            modifier = Modifier.padding(20.dp)

        ) {
            item {
                Text(
                    text = cul_Text,
                    fontSize = 30.sp,

                    modifier = Modifier
                        .fillMaxSize()
                        .heightIn(min = 30.dp)
                        .padding(10.dp)
                )
            }//計算内容表示
            item {
                Text(
                    text = cul_num,
                    fontSize = 30.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(10.dp)
                )
            }
            //Spacer(modifier = Modifier.height(10.dp))
            item {
                Row(modifier = Modifier.fillMaxSize()
                    .padding(top = 60.dp))
                {
                    setbutton("1", Modifier.weight(1f))
                    setbutton("2", Modifier.weight(1f))
                    setbutton("3", Modifier.weight(1f))
                    Button(onClick = {
                        culMark("+")
                    }) {
                        Text(text = "+", fontSize = 30.sp)
                    }



                }
            }
            item {
                Row() {
                    setbutton("4")
                    setbutton("5")
                    setbutton("6")
                    Button(onClick = {
                        culMark("-")
                    }) {
                        Text(text = "-", fontSize = 30.sp)
                    }
                }
            }
            item {
                Row() {
                    setbutton("7")
                    setbutton("8")
                    setbutton("9")
                    Button(onClick = {
                        culMark("%")
                    }) {
                        Text(text = "%", fontSize = 30.sp)
                    }
                }
            }
            item {
                Row() {
                    Button(onClick = {
                        cul_Text = ""
                        cul_num = ""
                        numA = "0"
                        numB = "0"
                        cul_mark = ""
                    }) {
                        Text(text = "C")
                    }

                    Button(onClick = {
                        buttonSet(0)
                    }) {
                        Text(text = 0.toString())
                    }
                    Button(onClick = {
                        if (cul_Text != "" && cul_num != "" && cul_Text.indexOf("=") == -1) {
                            numB = cul_num
                            result = cul(BigDecimal(numA), BigDecimal(numB), cul_mark)
                            cul_num = result
                            cul_Text = "$numA$cul_mark$numB="
                            if (result.take(1) == "E") {
                                cul_num = result.drop(1)
                                errorText = "割り切れません"
                                showDialog = true
                                cul_Text = "$numA$cul_mark$numB="
                                cul_mark = ""
                            } else if (result == "桁あふれ") {
                                errorText = result
                                cul_num = ""
                                showDialog = true
                                cul_num = numA
                                cul_Text = ""

                            }
                            cul_mark = ""

                        }

                    }) {
                        Text(text = "=")
                    }
                    Button(onClick = {
                        culMark("×")
                    }) {
                        Text(text = "×")
                    }
                }
                Button(onClick = {
                    if (cul_num != "" && cul_num.indexOf(".") == -1)//cul_numが空じゃなくて小数点がなかった場合
                    {
                        cul_num += "."
                    }
                }
                ) {
                    Text(text = ".")
                }
                AlertDialogSample()

            }
        }

    }


}


@Preview(showBackground = true)
@Composable
fun MainPreview() {
    DentakuTheme {

    }
}