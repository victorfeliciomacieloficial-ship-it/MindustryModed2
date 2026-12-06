package nitis.imageMsch;

import arc.Core;
import arc.Events;
import arc.struct.Seq;
import mindustry.ClientLauncher;
import mindustry.Vars;
import mindustry.core.Version;
import mindustry.game.EventType.ResizeEvent;
import mindustry.gen.Icon;
import mindustry.mod.Mod;
import mindustry.ui.dialogs.ExtSchematicsDialog;
import mindustry.ui.dialogs.SchematicsDialog;
import mindustry.ui.fragments.MenuFragment.MenuButton;

public class ImageMschMod extends Mod{
    public static ExtSchematicsDialog schematics;

    @Override
    public void init(){
        ClientLauncher.runOnClientLoad(() -> {
            SchematicsDialog vanilla = Vars.ui.schematics;
            if(!(vanilla instanceof ExtSchematicsDialog)){
                Vars.ui.schematics = schematics = new ExtSchematicsDialog();
            }

            // the main-menu "Schematics" button is a method reference bound to the original dialog
            // at UI construction time, so swapping Vars.ui.schematics never reaches it - repoint it
            repointMenuSchematicsButton();

            // Mobile has no desktopButtons, so the menu button keeps opening the vanilla dialog.
            // Forward it to the extended one instead.
            if(Core.app.isMobile() && !(vanilla instanceof ExtSchematicsDialog)){
                redirectToExtended(vanilla);
            }

            if(Core.app.isDesktop()){
                Core.app.addListener(new FileDropListener());

                if(isDragAndDropAllowed()){
                    SDL3LinkDropWatcher.register();
                }
            }
        });
    }

    /** Rebinds the main-menu Schematics button to the swapped dialog and rebuilds the menu. */
    private void repointMenuSchematicsButton(){
        if(Vars.ui.menufrag == null || Vars.ui.menufrag.desktopButtons == null) return;

        for(MenuButton b : Vars.ui.menufrag.desktopButtons){
            if(b.submenu == null) continue;
            Seq<MenuButton> subs = b.submenu;
            for(int i = 0; i < subs.size; i++){
                if(subs.get(i).text.equals("@schematics")){
                    subs.set(i, new MenuButton("@schematics", Icon.paste, Vars.ui.schematics::show));
                    Core.app.post(() -> Events.fire(new ResizeEvent()));
                    return;
                }
            }
        }
    }

    public static boolean isDragAndDropAllowed() { // v9 uses SDL3, while v8 uses SDL2
        return Version.number >= 9;
    }

    /** Image clipboard needs the desktop-only LWJGL SDL3 bindings, which do not exist on Android. */
    public static boolean isImageClipboardSupported() {
        return Core.app.isDesktop() && Version.number >= 9;
    }

    /** Whenever the vanilla dialog gets opened (e.g. by the mobile main-menu button), swap it for ours. */
    private void redirectToExtended(SchematicsDialog vanilla){
        vanilla.shown(() -> Core.app.post(() -> {
            vanilla.hide();
            if(schematics != null) schematics.show();
        }));
    }
}
