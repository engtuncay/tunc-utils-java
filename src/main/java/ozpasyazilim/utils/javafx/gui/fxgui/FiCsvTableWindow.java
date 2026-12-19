package ozpasyazilim.utils.javafx.gui.fxgui;

import ozpasyazilim.utils.javafx.fxwindow.FxWindowCont;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxTableMigV2;

public class FiCsvTableWindow extends FxWindowCont {

    @Override
    public void initCont() {
        super.initCont();

        FxTableMigV2 fxTable = new FxTableMigV2();
        getModView().getMigContent().addGrowPushSpan(fxTable);


    }
}
