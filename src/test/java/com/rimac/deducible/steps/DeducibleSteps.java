package com.rimac.deducible.steps;

import static org.junit.Assert.assertEquals;
import com.rimac.deducible.util.ExtractorDeducible;
import io.cucumber.java.es.*;

public class DeducibleSteps {
    private String texto;
    private String respuesta;

    @Dado("la póliza tiene un deducible en forma del {string}")
    public void elDeducibleEs(String texto) {
        this.texto = texto;
    }

    @Cuando("ejecutamos el conversor de deducible")
    public void extraigoLosDeducibles() {
        this.respuesta = ExtractorDeducible.extractor(this.texto);
    }

    @Entonces("obtenemos la parametrización del deducible en {string}")
    public void elResultadoDebeSer(String esperado) throws Exception {
        assertEquals(esperado, respuesta);
    }
}
